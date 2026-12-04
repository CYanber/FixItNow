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

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    public List<ProviderOption> availableProviders() {
        return userRepository.findByRole(Role.PROVIDER).stream()
                .filter(p -> p.isVerified() && p.isEnabled() && !p.getServices().isEmpty())
                .map(p -> new ProviderOption(p.getId(), p.getFullName(), p.getServices()))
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

    private Booking fromRequest(String id, String customerId, BookingRequest req, LocalDateTime createdAt) {
        BookingRules.checkSchedule(req.date(), req.time(), LocalDateTime.now());
        User provider = userRepository.findById(req.providerId())
                .filter(p -> p.getRole() == Role.PROVIDER && p.isVerified() && p.isEnabled())
                .orElseThrow(() -> new BadRequestException("Choose a verified provider"));
        if (!provider.getServices().contains(req.serviceType())) {
            throw new BadRequestException("This provider does not offer the selected service");
        }
        String address = req.address().trim();
        String description = req.description().trim();
        if (address.length() < 5 || description.length() < 10) {
            throw new BadRequestException("Enter a full address and describe the problem in at least 10 characters");
        }
        return new Booking(id, customerId, provider.getId(), req.serviceType(), req.date(), req.time(),
                address, description, BookingStatus.PENDING, createdAt);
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
