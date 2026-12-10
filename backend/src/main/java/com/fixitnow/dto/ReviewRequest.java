package com.fixitnow.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotNull(message = "Choose a rating from 1 to 5")
        @Min(value = 1, message = "Rating must be 1 to 5")
        @Max(value = 5, message = "Rating must be 1 to 5")
        Integer rating,

        @Size(max = 300, message = "Comment must be at most 300 characters")
        String comment
) {
}
