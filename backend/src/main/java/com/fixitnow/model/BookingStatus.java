package com.fixitnow.model;

public enum BookingStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    CANCELLED,
    COMPLETED;

    /** An active booking holds the provider's time slot. */
    public boolean isActive() {
        return this == PENDING || this == ACCEPTED;
    }
}
