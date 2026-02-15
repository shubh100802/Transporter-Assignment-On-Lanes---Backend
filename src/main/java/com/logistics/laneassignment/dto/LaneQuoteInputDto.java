package com.logistics.laneassignment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LaneQuoteInputDto(
        @NotNull(message = "Lane quote laneId is required")
        Long laneId,
        @NotNull(message = "Lane quote value is required")
        @Positive(message = "Lane quote must be positive")
        Integer quote
) {
}
