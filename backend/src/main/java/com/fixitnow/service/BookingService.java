package com.fixitnow.service;

import com.fixitnow.dto.BookingRequest;
import com.fixitnow.dto.BookingResponse;
import com.fixitnow.dto.ProviderOption;
import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.Booking;
import com.fixitnow.model.BookingStatus;
import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import com.fixitnow.repository.BookingRepository;
import com.fixitnow.repository.UserRepository;
import org.springframework.stereotype.Service;

import com.fixitnow.dto.EarningsResponse;
import com.fixitnow.dto.PayRequest;
import com.fixitnow.dto.RevenueReport;
import com.fixitnow.dto.ReviewRequest;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    /** Verified providers who set services and a rate, filtered by the customer's choices. */
    public List<String> serviceNames() {
        return userRepository.findByRole(Role.PROVIDER).stream()
                .filter(p -> p.isVerified() && p.isEnabled() && p.getRate() > 0)
                .flatMap(p -> p.getServices().stream())
                .distinct().sorted().toList();
    }

    public List<ProviderOption> searchProviders(String serviceFilter, Double minRating, Integer maxPrice) {
        String service = serviceFilter == null || serviceFilter.isBlank() ? null : ServiceNames.normalize(serviceFilter);
        Map<String, List<Integer>> ratings = new HashMap<>();
        for (Booking b : bookingRepository.findAll()) {
            if (b.rating() != null) {
                ratings.computeIfAbsent(b.providerId(), k -> new java.util.ArrayList<>()).add(b.rating());
            }
        }
        return userRepository.findByRole(Role.PROVIDER).stream()
                .filter(p -> p.isVerified() && p.isEnabled() && !p.getServices().isEmpty() && p.getRate() > 0)
                .filter(p -> service == null || p.getServices().contains(service))
                .filter(p -> maxPrice == null || p.getRate() <= maxPrice)
                .map(p -> {
                    List<Integer> given = ratings.getOrDefault(p.getId(), List.of());
                    Double average = given.isEmpty() ? null
                            : Math.round(given.stream().mapToInt(Integer::intValue).average().orElse(0) * 10) / 10.0;
                    return new ProviderOption(p.getId(), p.getFullName(), p.getServices(), p.getRate(),
                            average, given.size());
                })
                .filter(o -> minRating == null || (o.averageRating() != null && o.averageRating() >= minRating))
                .sorted(Comparator.comparing((ProviderOption o) -> o.averageRating() == null ? 0.0 : o.averageRating())
                        .reversed().thenComparingInt(ProviderOption::rate))
                .toList();
    }

    public List<BookingResponse> forCustomer(User customer) {
        return toResponses(bookingRepository.findByCustomer(customer.getId()));
    }

    public List<BookingResponse> forProvider(User provider) {
        return toResponses(bookingRepository.findByProvider(provider.getId()));
    }

    public List<BookingResponse> all() {
        return toResponses(bookingRepository.findAll());
    }

    public BookingResponse create(User customer, BookingRequest req) {
        Booking draft = fromRequest(null, customer.getId(), req, LocalDateTime.now());
        return toResponse(bookingRepository.create(draft));
    }

    public BookingResponse update(User customer, String id, BookingRequest req) {
        Booking existing = bookingRepository.findById(id);
        requireOwner(existing.customerId(), customer);
        Booking changed = fromRequest(id, customer.getId(), req, existing.createdAt());
        bookingRepository.update(changed, stored -> {
            requireOwner(stored.customerId(), customer);
            BookingRules.checkEditable(stored.status());
        });
        return toResponse(changed);
    }

    public BookingResponse cancel(User customer, String id) {
        bookingRepository.changeStatus(id, BookingStatus.CANCELLED, stored -> {
            requireOwner(stored.customerId(), customer);
            BookingRules.checkTransition(stored.status(), BookingStatus.CANCELLED);
        });
        return toResponse(bookingRepository.findById(id));
    }

    public void delete(User customer, String id) {
        bookingRepository.delete(id, stored -> {
            requireOwner(stored.customerId(), customer);
            BookingRules.checkDeletable(stored.status());
        });
    }

    public EarningsResponse earnings(User provider) {
        return BookingReports.earnings(bookingRepository.findByProvider(provider.getId()));
    }

    public RevenueReport revenue() {
        Map<String, User> cache = new HashMap<>();
        return BookingReports.revenue(bookingRepository.findAll(),
                id -> Optional.ofNullable(lookup(cache, id)).map(User::getFullName).orElse("Unknown"));
    }

    /** Accept, decline or complete a booking assigned to this provider. */
    public BookingResponse respond(User provider, String id, BookingStatus next) {
        if (!provider.isVerified()) {
            throw new BadRequestException("Your account has not been verified yet");
        }
        bookingRepository.changeStatus(id, next, stored -> {
            requireOwner(stored.providerId(), provider);
            BookingRules.checkTransition(stored.status(), next);
        });
        return toResponse(bookingRepository.findById(id));
    }

    public BookingResponse review(User customer, String id, ReviewRequest req) {
        String comment = req.comment() == null || req.comment().isBlank() ? null : req.comment().trim();
        Map<String, Object> updates = new HashMap<>();
        updates.put("rating", req.rating());
        updates.put("review", comment);
        bookingRepository.modify(id, stored -> {
            requireOwner(stored.customerId(), customer);
            BookingRules.checkReviewable(stored.status(), stored.rating());
        }, updates);
        return toResponse(bookingRepository.findById(id));
    }

    /** Simulated payment: no money moves; the payment is recorded and a receipt number is issued. */
    public BookingResponse pay(User customer, String id, PayRequest req) {
        Map<String, Object> updates = new HashMap<>();
        Booking existing = bookingRepository.findById(id);
        requireOwner(existing.customerId(), customer);
        if (existing.price() < 1) {
            // Booked before the provider had set a rate: price it at the provider's current rate.
            int rate = userRepository.findById(existing.providerId()).map(User::getRate).orElse(0);
            if (rate < 1) {
                throw new BadRequestException("The provider has not set a rate yet, so this booking cannot be paid");
            }
            updates.put("price", rate);
        }
        updates.put("paymentMethod", req.method());
        updates.put("receiptNo", "RCPT-" + id.substring(0, Math.min(8, id.length())).toUpperCase());
        updates.put("paidAt", LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        bookingRepository.modify(id, stored -> {
            requireOwner(stored.customerId(), customer);
            BookingRules.checkPayable(stored.status(), stored.receiptNo());
        }, updates);
        return toResponse(bookingRepository.findById(id));
    }

    private Booking fromRequest(String id, String customerId, BookingRequest req, LocalDateTime createdAt) {
        BookingRules.checkSchedule(req.date(), req.time(), LocalDateTime.now());
        User provider = userRepository.findById(req.providerId())
                .filter(p -> p.getRole() == Role.PROVIDER && p.isVerified() && p.isEnabled())
                .orElseThrow(() -> new BadRequestException("Choose a verified provider"));
        String serviceType = ServiceNames.normalize(req.serviceType());
        if (!provider.getServices().contains(serviceType)) {
            throw new BadRequestException("This provider does not offer the selected service");
        }
        String address = req.address().trim();
        String description = req.description().trim();
        if (provider.getRate() < 1) {
            throw new BadRequestException("This provider has not set a rate yet");
        }
        if (address.length() < 5 || description.length() < 10) {
            throw new BadRequestException("Enter a full address and describe the problem in at least 10 characters");
        }
        return new Booking(id, customerId, provider.getId(), serviceType, req.date(), req.time(),
                address, description, BookingStatus.PENDING, createdAt,
                provider.getRate(), null, null, null, null, null);
    }

    /** "Not found" rather than "forbidden", so other people's booking IDs are not revealed. */
    private void requireOwner(String ownerId, User user) {
        if (!ownerId.equals(user.getId())) {
            throw new NotFoundException("Booking not found");
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return toResponses(List.of(booking)).get(0);
    }

    private List<BookingResponse> toResponses(List<Booking> bookings) {
        Map<String, User> cache = new HashMap<>();
        return bookings.stream()
                .map(b -> BookingResponse.from(b, lookup(cache, b.customerId()), lookup(cache, b.providerId())))
                .toList();
    }

    private User lookup(Map<String, User> cache, String id) {
        return cache.computeIfAbsent(id, key -> userRepository.findById(key).orElse(null));
    }
}
