package com.fixitnow.service;

import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.model.Booking;
import com.fixitnow.model.BookingStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingRulesTest {

    private final LocalDateTime now = LocalDateTime.of(2026, 12, 4, 10, 30);
    private final LocalDate today = now.toLocalDate();

    @Test
    void acceptsAFutureSlotInWorkingHours() {
        assertDoesNotThrow(() -> BookingRules.checkSchedule(today, LocalTime.of(11, 0), now));
        assertDoesNotThrow(() -> BookingRules.checkSchedule(today.plusDays(90), LocalTime.of(17, 0), now));
    }

    @Test
    void rejectsPastOutOfHoursAndTooFarAhead() {
        assertThrows(BadRequestException.class, () -> BookingRules.checkSchedule(today, LocalTime.of(10, 0), now));
        assertThrows(BadRequestException.class, () -> BookingRules.checkSchedule(today.plusDays(1), LocalTime.of(7, 0), now));
        assertThrows(BadRequestException.class, () -> BookingRules.checkSchedule(today.plusDays(1), LocalTime.of(18, 0), now));
        assertThrows(BadRequestException.class, () -> BookingRules.checkSchedule(today.plusDays(1), LocalTime.of(9, 30), now));
        assertThrows(BadRequestException.class, () -> BookingRules.checkSchedule(today.plusDays(91), LocalTime.of(9, 0), now));
    }

    @Test
    void followsTheStatusFlow() {
        assertDoesNotThrow(() -> BookingRules.checkTransition(BookingStatus.PENDING, BookingStatus.ACCEPTED));
        assertDoesNotThrow(() -> BookingRules.checkTransition(BookingStatus.ACCEPTED, BookingStatus.COMPLETED));
        assertDoesNotThrow(() -> BookingRules.checkTransition(BookingStatus.ACCEPTED, BookingStatus.CANCELLED));
        assertThrows(ConflictException.class, () -> BookingRules.checkTransition(BookingStatus.PENDING, BookingStatus.COMPLETED));
        assertThrows(ConflictException.class, () -> BookingRules.checkTransition(BookingStatus.CANCELLED, BookingStatus.ACCEPTED));
        assertThrows(ConflictException.class, () -> BookingRules.checkTransition(BookingStatus.COMPLETED, BookingStatus.CANCELLED));
    }

    @Test
    void allowsOneReviewAndOnePaymentAfterCompletion() {
        assertDoesNotThrow(() -> BookingRules.checkReviewable(BookingStatus.COMPLETED, null));
        assertThrows(ConflictException.class, () -> BookingRules.checkReviewable(BookingStatus.ACCEPTED, null));
        assertThrows(ConflictException.class, () -> BookingRules.checkReviewable(BookingStatus.COMPLETED, 4));
        assertDoesNotThrow(() -> BookingRules.checkPayable(BookingStatus.COMPLETED, null));
        assertThrows(ConflictException.class, () -> BookingRules.checkPayable(BookingStatus.PENDING, null));
        assertThrows(ConflictException.class, () -> BookingRules.checkPayable(BookingStatus.COMPLETED, "RCPT-1"));
    }

    private Booking booking(String provider, String service, BookingStatus status, int price, String receipt) {
        return new Booking("b", "c", provider, service, today, LocalTime.of(9, 0), "addr", "desc", status, now,
                price, null, null, receipt == null ? null : "CASH", receipt, null);
    }

    @Test
    void countsOnlyPaidBookingsAsEarnedAndRevenue() {
        List<Booking> all = List.of(
                booking("p1", "Plumbing", BookingStatus.COMPLETED, 400, "R1"),
                booking("p1", "Aircon", BookingStatus.COMPLETED, 600, "R2"),
                booking("p2", "Plumbing", BookingStatus.COMPLETED, 300, null),
                booking("p2", "Plumbing", BookingStatus.PENDING, 300, null));
        var mine = BookingReports.earnings(all.subList(0, 3));
        assertEquals(1000, mine.totalEarned());
        assertEquals(2, mine.paidCount());
        assertEquals(300, mine.awaitingAmount());
        var report = BookingReports.revenue(all, id -> "Name " + id);
        assertEquals(1000, report.totalRevenue());
        assertEquals(300, report.awaitingAmount());
        assertEquals(2, report.byService().size());
        assertEquals("Name p1", report.byProvider().get(0).label());
    }

    @Test
    void keepsServiceNamesConsistent() {
        assertEquals("Aircon", ServiceNames.normalize("AIRCON"));
        assertEquals("Air Con Repair", ServiceNames.normalize("  air   con REPAIR "));
        assertDoesNotThrow(() -> assertEquals(true, ServiceNames.isValid("Carpentry")));
        assertEquals(false, ServiceNames.isValid("A"));
        assertEquals(false, ServiceNames.isValid("Fix<script>"));
        assertEquals(false, ServiceNames.isValid("12345"));
    }

    @Test
    void limitsEditingAndDeleting() {
        assertDoesNotThrow(() -> BookingRules.checkEditable(BookingStatus.PENDING));
        assertThrows(ConflictException.class, () -> BookingRules.checkEditable(BookingStatus.ACCEPTED));
        assertDoesNotThrow(() -> BookingRules.checkDeletable(BookingStatus.DECLINED));
        assertThrows(ConflictException.class, () -> BookingRules.checkDeletable(BookingStatus.COMPLETED));
    }
}
