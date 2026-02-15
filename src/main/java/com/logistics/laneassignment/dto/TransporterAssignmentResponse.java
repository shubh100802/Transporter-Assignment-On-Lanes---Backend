package com.logistics.laneassignment.dto;

import java.util.List;

public record TransporterAssignmentResponse(
        String status,
        long totalCost,
        List<LaneAssignmentDto> assignments,
        List<Long> selectedTransporters
) {
}
