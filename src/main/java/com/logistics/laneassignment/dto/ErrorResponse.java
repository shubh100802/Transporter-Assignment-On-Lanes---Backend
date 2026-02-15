package com.logistics.laneassignment.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        String status,
        String message,
        List<String> details,
        Instant timestamp
) {
}
