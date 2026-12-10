package com.fixitnow.controller;

import com.fixitnow.dto.BookingRequest;
import com.fixitnow.dto.BookingResponse;
import com.fixitnow.dto.EarningsResponse;
import com.fixitnow.dto.PayRequest;
import com.fixitnow.dto.RevenueReport;
import com.fixitnow.dto.ProviderOption;
import com.fixitnow.dto.ReviewRequest;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.BookingStatus;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import com.fixitnow.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Booking endpoints. Role rules come from SecurityConfig
 * (/api/customer/**, /api/provider/**, /api/admin/**); ownership is checked in BookingService.
 */
@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    @GetMapping("/customer/services")
    public List<String> services() {
        return bookingService.serviceNames();
    }

    @GetMapping("/customer/providers")
    public List<ProviderOption> providers(@RequestParam(required = false) String service,
                                          @RequestParam(required = false) Double minRating,
                                          @RequestParam(required = false) Integer maxPrice) {
        return bookingService.searchProviders(service, minRating, maxPrice);
    }

    @GetMapping("/customer/bookings")
    public List<BookingResponse> myBookings(Authentication auth) {
        return bookingService.forCustomer(current(auth));
    }

    @PostMapping("/customer/bookings")
    public ResponseEntity<BookingResponse> create(Authentication auth, @Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(current(auth), request));
    }

    @PutMapping("/customer/bookings/{id}")
    public BookingResponse update(Authentication auth, @PathVariable String id,
                                  @Valid @RequestBody BookingRequest request) {
        return bookingService.update(current(auth), id, request);
    }

    @PatchMapping("/customer/bookings/{id}/cancel")
    public BookingResponse cancel(Authentication auth, @PathVariable String id) {
        return bookingService.cancel(current(auth), id);
    }

    @PostMapping("/customer/bookings/{id}/review")
    public BookingResponse review(Authentication auth, @PathVariable String id,
                                  @Valid @RequestBody ReviewRequest request) {
        return bookingService.review(current(auth), id, request);
    }

    @PatchMapping("/customer/bookings/{id}/pay")
    public BookingResponse pay(Authentication auth, @PathVariable String id,
                               @Valid @RequestBody PayRequest request) {
        return bookingService.pay(current(auth), id, request);
    }

    @DeleteMapping("/customer/bookings/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable String id) {
        bookingService.delete(current(auth), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/provider/bookings")
    public List<BookingResponse> requests(Authentication auth) {
        return bookingService.forProvider(current(auth));
    }

    @PatchMapping("/provider/bookings/{id}/accept")
    public BookingResponse accept(Authentication auth, @PathVariable String id) {
        return bookingService.respond(current(auth), id, BookingStatus.ACCEPTED);
    }

    @PatchMapping("/provider/bookings/{id}/decline")
    public BookingResponse decline(Authentication auth, @PathVariable String id) {
        return bookingService.respond(current(auth), id, BookingStatus.DECLINED);
    }

    @PatchMapping("/provider/bookings/{id}/complete")
    public BookingResponse complete(Authentication auth, @PathVariable String id) {
        return bookingService.respond(current(auth), id, BookingStatus.COMPLETED);
    }

    @GetMapping("/provider/earnings")
    public EarningsResponse earnings(Authentication auth) {
        return bookingService.earnings(current(auth));
    }

    @GetMapping("/admin/revenue")
    public RevenueReport revenue() {
        return bookingService.revenue();
    }

    @GetMapping("/admin/bookings")
    public List<BookingResponse> allBookings() {
        return bookingService.all();
    }

    private User current(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
