package com.fixitnow.service;

import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.model.BookingStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
    void limitsEditingAndDeleting() {
        assertDoesNotThrow(() -> BookingRules.checkEditable(BookingStatus.PENDING));
        assertThrows(ConflictException.class, () -> BookingRules.checkEditable(BookingStatus.ACCEPTED));
        assertDoesNotThrow(() -> BookingRules.checkDeletable(BookingStatus.DECLINED));
        assertThrows(ConflictException.class, () -> BookingRules.checkDeletable(BookingStatus.COMPLETED));
    }
}
