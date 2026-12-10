package com.fixitnow.dto;

import com.fixitnow.model.Booking;
import com.fixitnow.model.BookingStatus;
import com.fixitnow.model.User;

import java.time.LocalDate;

public record BookingResponse(
        String id,
        String customerName,
        String customerPhone,
        String providerId,
        String providerName,
        String providerPhone,
        String serviceType,
        LocalDate date,
        String time,
        String address,
        String description,
        BookingStatus status,
        int price,
        Integer rating,
        String review,
        String paymentMethod,
        String receiptNo,
        String paidAt
) {
    public static BookingResponse from(Booking b, User customer, User provider) {
        return new BookingResponse(b.id(),
                customer == null ? "Unknown" : customer.getFullName(),
                customer == null ? null : customer.getPhone(),
                b.providerId(),
                provider == null ? "Unknown" : provider.getFullName(),
                provider == null ? null : provider.getPhone(),
                b.serviceType(), b.date(), b.time().toString(), b.address(), b.description(), b.status(),
                b.price(), b.rating(), b.review(), b.paymentMethod(), b.receiptNo(), b.paidAt());
    }
}
