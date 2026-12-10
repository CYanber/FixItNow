package com.fixitnow.repository;

import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.Booking;
import com.fixitnow.model.BookingStatus;
import com.fixitnow.service.ServiceNames;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Booking storage in Cloud Firestore.
 *
 * bookings/{id}                           one document per booking
 * bookingSlots/{providerId_date_hour}     exists while a booking holds that slot, which
 *                                         prevents a provider from being double-booked
 */
@Repository
public class BookingRepository {

    private static final String SLOT_TAKEN = "That provider is already booked for this date and time";

    private final Firestore firestore;
    private final CollectionReference bookings;
    private final CollectionReference slots;

    public BookingRepository(Firestore firestore) {
        this.firestore = firestore;
        this.bookings = firestore.collection("bookings");
        this.slots = firestore.collection("bookingSlots");
    }

    public Booking create(Booking draft) {
        DocumentReference ref = bookings.document();
        Booking booking = new Booking(ref.getId(), draft.customerId(), draft.providerId(), draft.serviceType(),
                draft.date(), draft.time(), draft.address(), draft.description(), BookingStatus.PENDING,
                LocalDateTime.now(), draft.price(), null, null, null, null, null);
        DocumentReference slot = slot(booking);

        RuntimeException failure = await(firestore.runTransaction(tx -> {
            if (tx.get(slot).get().exists()) {
                return new ConflictException(SLOT_TAKEN);
            }
            tx.create(slot, Map.<String, Object>of("bookingId", booking.id()));
            tx.create(ref, toData(booking));
            return null;
        }));
        rethrow(failure);
        return booking;
    }

    /** Replaces the editable fields. The check runs inside the transaction, on the stored booking. */
    public void update(Booking changed, Consumer<Booking> check) {
        DocumentReference ref = bookings.document(changed.id());
        RuntimeException failure = await(firestore.runTransaction(tx -> {
            DocumentSnapshot doc = tx.get(ref).get();
            if (!doc.exists()) {
                return new NotFoundException("Booking not found");
            }
            Booking stored = toBooking(doc);
            try {
                check.accept(stored);
            } catch (RuntimeException e) {
                return e;
            }
            DocumentReference oldSlot = slot(stored);
            DocumentReference newSlot = slot(changed);
            boolean moved = !oldSlot.getId().equals(newSlot.getId());
            if (moved && tx.get(newSlot).get().exists()) {
                return new ConflictException(SLOT_TAKEN);
            }
            if (moved) {
                tx.delete(oldSlot);
                tx.create(newSlot, Map.<String, Object>of("bookingId", changed.id()));
            }
            tx.set(ref, toData(changed));
            return null;
        }));
        rethrow(failure);
    }

    /** Changes the status and frees the slot when the booking is no longer active. */
    public void changeStatus(String id, BookingStatus next, Consumer<Booking> check) {
        DocumentReference ref = bookings.document(id);
        RuntimeException failure = await(firestore.runTransaction(tx -> {
            DocumentSnapshot doc = tx.get(ref).get();
            if (!doc.exists()) {
                return new NotFoundException("Booking not found");
            }
            Booking stored = toBooking(doc);
            try {
                check.accept(stored);
            } catch (RuntimeException e) {
                return e;
            }
            tx.update(ref, Map.<String, Object>of("status", next.name()));
            if (!next.isActive()) {
                tx.delete(slot(stored));
            }
            return null;
        }));
        rethrow(failure);
    }

    /** Changes some fields of a booking (review, payment). The check runs on the stored booking. */
    public void modify(String id, Consumer<Booking> check, Map<String, Object> updates) {
        DocumentReference ref = bookings.document(id);
        RuntimeException failure = await(firestore.runTransaction(tx -> {
            DocumentSnapshot doc = tx.get(ref).get();
            if (!doc.exists()) {
                return new NotFoundException("Booking not found");
            }
            try {
                check.accept(toBooking(doc));
            } catch (RuntimeException e) {
                return e;
            }
            tx.update(ref, updates);
            return null;
        }));
        rethrow(failure);
    }

    /** Only inactive bookings pass the check, and their slot has already been freed. */
    public void delete(String id, Consumer<Booking> check) {
        DocumentReference ref = bookings.document(id);
        RuntimeException failure = await(firestore.runTransaction(tx -> {
            DocumentSnapshot doc = tx.get(ref).get();
            if (!doc.exists()) {
                return new NotFoundException("Booking not found");
            }
            try {
                check.accept(toBooking(doc));
            } catch (RuntimeException e) {
                return e;
            }
            tx.delete(ref);
            return null;
        }));
        rethrow(failure);
    }

    public Booking findById(String id) {
        DocumentSnapshot doc = await(bookings.document(id).get());
        if (!doc.exists()) {
            throw new NotFoundException("Booking not found");
        }
        return toBooking(doc);
    }

    public List<Booking> findByCustomer(String customerId) {
        return list(bookings.whereEqualTo("customerId", customerId));
    }

    public List<Booking> findByProvider(String providerId) {
        return list(bookings.whereEqualTo("providerId", providerId));
    }

    public List<Booking> findAll() {
        return list(bookings);
    }

    /** Sorted here, newest appointment first, so no composite Firestore index is needed. */
    private List<Booking> list(Query query) {
        return await(query.get()).getDocuments().stream()
                .map(this::toBooking)
                .sorted(Comparator.comparing(Booking::date).thenComparing(Booking::time).reversed())
                .toList();
    }

    private DocumentReference slot(Booking b) {
        return slots.document(b.providerId() + "_" + b.date() + "_" + b.time().getHour());
    }

    private Map<String, Object> toData(Booking b) {
        Map<String, Object> data = new HashMap<>();
        data.put("customerId", b.customerId());
        data.put("providerId", b.providerId());
        data.put("serviceType", b.serviceType());
        data.put("date", b.date().toString());
        data.put("time", b.time().toString());
        data.put("address", b.address());
        data.put("description", b.description());
        data.put("status", b.status().name());
        data.put("price", b.price());
        data.put("rating", b.rating());
        data.put("review", b.review());
        data.put("paymentMethod", b.paymentMethod());
        data.put("receiptNo", b.receiptNo());
        data.put("paidAt", b.paidAt());
        data.put("createdAt", Timestamp.ofTimeSecondsAndNanos(
                b.createdAt().atZone(ZoneId.systemDefault()).toEpochSecond(), 0));
        return data;
    }

    private Booking toBooking(DocumentSnapshot doc) {
        Timestamp createdAt = doc.getTimestamp("createdAt");
        return new Booking(
                doc.getId(),
                doc.getString("customerId"),
                doc.getString("providerId"),
                ServiceNames.normalize(doc.getString("serviceType")),
                LocalDate.parse(doc.getString("date")),
                LocalTime.parse(doc.getString("time")),
                doc.getString("address"),
                doc.getString("description"),
                BookingStatus.valueOf(doc.getString("status")),
                LocalDateTime.ofInstant(createdAt.toDate().toInstant(), ZoneId.systemDefault()),
                doc.getLong("price") == null ? 0 : doc.getLong("price").intValue(),
                doc.getLong("rating") == null ? null : doc.getLong("rating").intValue(),
                doc.getString("review"),
                doc.getString("paymentMethod"),
                doc.getString("receiptNo"),
                doc.getString("paidAt"));
    }

    private static void rethrow(RuntimeException failure) {
        if (failure != null) {
            throw failure;
        }
    }

    private static <T> T await(ApiFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Firestore", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Firestore request failed", e.getCause());
        }
    }
}
