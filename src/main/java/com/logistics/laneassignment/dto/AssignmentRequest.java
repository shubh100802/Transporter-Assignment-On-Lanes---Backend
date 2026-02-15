package com.logistics.laneassignment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignmentRequest(
        @NotNull(message = "maxTransporters is required")
        @Positive(message = "maxTransporters must be greater than zero")
        Integer maxTransporters
) {
}
