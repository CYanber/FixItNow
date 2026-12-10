package com.fixitnow.dto;

import jakarta.validation.constraints.*;

public record PayRequest(
        @NotBlank(message = "Choose a payment method")
        @Pattern(regexp = "^(CASH|GCASH|CARD)$", message = "Choose a valid payment method")
        String method
) {
}
