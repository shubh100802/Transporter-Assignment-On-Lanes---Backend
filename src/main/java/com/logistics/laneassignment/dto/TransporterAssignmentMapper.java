package com.logistics.laneassignment.dto;

import com.logistics.laneassignment.algorithm.LaneAssignmentCandidate;
import com.logistics.laneassignment.algorithm.OptimizationResult;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TransporterAssignmentMapper {

    public TransporterAssignmentResponse toResponse(OptimizationResult optimizationResult) {
        List<LaneAssignmentDto> assignments = optimizationResult.assignments()
                .stream()
                .map(this::toLaneAssignmentDto)
                .toList();

        return new TransporterAssignmentResponse(
                "success",
                optimizationResult.totalCost(),
                assignments,
                optimizationResult.selectedTransporterIds()
        );
    }

    private LaneAssignmentDto toLaneAssignmentDto(LaneAssignmentCandidate candidate) {
        return new LaneAssignmentDto(candidate.laneId(), candidate.transporterId());
    }
}
