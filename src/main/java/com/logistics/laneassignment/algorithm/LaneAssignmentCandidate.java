package com.logistics.laneassignment.algorithm;

public record LaneAssignmentCandidate(
        Long laneId,
        Long transporterId,
        int quote
) {
}
