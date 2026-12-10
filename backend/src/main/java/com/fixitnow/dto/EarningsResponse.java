package com.fixitnow.dto;

/** Provider earnings. Only paid bookings count as earned. */
public record EarningsResponse(int totalEarned, int paidCount, int awaitingAmount, int awaitingCount) {
}
