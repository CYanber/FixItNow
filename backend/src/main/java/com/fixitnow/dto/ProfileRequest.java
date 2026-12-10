package com.fixitnow.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public record ProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @Pattern(regexp = "^$|^[0-9+()\\-\\s]{7,20}$", message = "Enter a valid phone number")
        String phone,

        List<String> services,

        @Min(value = 0, message = "Rate cannot be negative")
        @Max(value = 100000, message = "Rate must be at most 100000")
        Integer rate
) {
}
