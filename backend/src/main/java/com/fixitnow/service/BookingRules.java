package com.fixitnow.service;

import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.model.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Business rules for bookings. No framework or database code, so they are easy to test. */
public final class BookingRules {

    public static final int FIRST_HOUR = 8;
    public static final int LAST_HOUR = 17;
    public static final int MAX_DAYS_AHEAD = 90;

    private BookingRules() {
    }

    public static void checkSchedule(LocalDate date, LocalTime time, LocalDateTime now) {
        if (time.getMinute() != 0 || time.getSecond() != 0 || time.getNano() != 0
                || time.getHour() < FIRST_HOUR || time.getHour() > LAST_HOUR) {
            throw new BadRequestException("Choose a time on the hour between 08:00 and 17:00");
        }
        if (!LocalDateTime.of(date, time).isAfter(now)) {
            throw new BadRequestException("The booking must be in the future");
        }
        if (date.isAfter(now.toLocalDate().plusDays(MAX_DAYS_AHEAD))) {
            throw new BadRequestException("Bookings can be made up to 90 days ahead");
        }
    }

    public static void checkEditable(BookingStatus current) {
        if (current != BookingStatus.PENDING) {
            throw new ConflictException("Only pending bookings can be edited");
        }
    }

    public static void checkTransition(BookingStatus current, BookingStatus next) {
        boolean allowed = switch (next) {
            case ACCEPTED, DECLINED -> current == BookingStatus.PENDING;
            case COMPLETED -> current == BookingStatus.ACCEPTED;
            case CANCELLED -> current.isActive();
            case PENDING -> false;
        };
        if (!allowed) {
            throw new ConflictException("A " + current.name().toLowerCase() + " booking cannot be changed to "
                    + next.name().toLowerCase());
        }
    }

    public static void checkReviewable(BookingStatus current, Integer existingRating) {
        if (current != BookingStatus.COMPLETED) {
            throw new ConflictException("You can review a booking only after it is completed");
        }
        if (existingRating != null) {
            throw new ConflictException("You already reviewed this booking");
        }
    }

    public static void checkPayable(BookingStatus current, String receiptNo) {
        if (current != BookingStatus.COMPLETED) {
            throw new ConflictException("Only completed bookings can be paid");
        }
        if (receiptNo != null) {
            throw new ConflictException("This booking is already paid");
        }
    }

    public static void checkDeletable(BookingStatus current) {
        if (current != BookingStatus.CANCELLED && current != BookingStatus.DECLINED) {
            throw new ConflictException("Only cancelled or declined bookings can be deleted");
        }
    }
}
