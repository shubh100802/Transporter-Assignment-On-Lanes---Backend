package com.logistics.laneassignment.algorithm;

import java.util.List;

public record OptimizationResult(
        long totalCost,
        List<Long> selectedTransporterIds,
        List<LaneAssignmentCandidate> assignments
) {
}
