package com.logistics.laneassignment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record TransporterInputRequest(
        @NotEmpty(message = "Lanes cannot be empty")
        List<@Valid LaneInputDto> lanes,
        @NotEmpty(message = "Transporters cannot be empty")
        List<@Valid TransporterInputDto> transporters
) {
}
