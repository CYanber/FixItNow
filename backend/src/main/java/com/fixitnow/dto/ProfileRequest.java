package com.fixitnow.dto;

import com.fixitnow.model.ServiceType;
import jakarta.validation.constraints.*;

import java.util.List;

public record ProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @Pattern(regexp = "^$|^[0-9+()\\-\\s]{7,20}$", message = "Enter a valid phone number")
        String phone,

        List<ServiceType> services
) {
}
