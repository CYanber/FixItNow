package com.fixitnow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * A document in the "bookings" collection. customerId and providerId point to documents
 * in the "users" collection.
 */
public record Booking(
        String id,
        String customerId,
        String providerId,
        String serviceType,
        LocalDate date,
        LocalTime time,
        String address,
        String description,
        BookingStatus status,
        LocalDateTime createdAt,
        int price,
        Integer rating,
        String review,
        String paymentMethod,
        String receiptNo,
        String paidAt
) {
}
