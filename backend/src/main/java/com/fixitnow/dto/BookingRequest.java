package com.fixitnow.dto;

import com.fixitnow.model.ServiceType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(
        @NotBlank(message = "Choose a provider")
        @Pattern(regexp = "^$|^[A-Za-z0-9]+$", message = "Choose a provider from the list")
        String providerId,

        @NotNull(message = "Choose a service")
        ServiceType serviceType,

        @NotNull(message = "Choose a date")
        LocalDate date,

        @NotNull(message = "Choose a time")
        LocalTime time,

        @NotBlank(message = "Address is required")
        @Size(min = 5, max = 200, message = "Address must be 5-200 characters")
        String address,

        @NotBlank(message = "Describe the problem")
        @Size(min = 10, max = 500, message = "Description must be 10-500 characters")
        String description
) {
}
