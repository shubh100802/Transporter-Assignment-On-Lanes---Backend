package com.logistics.laneassignment.controller;

import com.logistics.laneassignment.dto.ApiStatusResponse;
import com.logistics.laneassignment.dto.AssignmentRequest;
import com.logistics.laneassignment.dto.TransporterInputRequest;
import com.logistics.laneassignment.dto.TransporterAssignmentResponse;
import com.logistics.laneassignment.service.TransporterAssignmentService;
import com.logistics.laneassignment.service.TransporterInputService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transporters")
public class TransporterController {

    private static final Logger log = LoggerFactory.getLogger(TransporterController.class);

    private final TransporterInputService transporterInputService;
    private final TransporterAssignmentService transporterAssignmentService;

    public TransporterController(
            TransporterInputService transporterInputService,
            TransporterAssignmentService transporterAssignmentService
    ) {
        this.transporterInputService = transporterInputService;
        this.transporterAssignmentService = transporterAssignmentService;
    }

    @PostMapping("/input")
    public ResponseEntity<ApiStatusResponse> saveInputData(@Valid @RequestBody TransporterInputRequest request) {
        log.debug("POST /api/v1/transporters/input called");
        ApiStatusResponse response = transporterInputService.saveInputData(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/assignment")
    public ResponseEntity<TransporterAssignmentResponse> generateAssignment(
            @Valid @RequestBody AssignmentRequest request
    ) {
        log.debug("POST /api/v1/transporters/assignment called with maxTransporters={}", request.maxTransporters());
        TransporterAssignmentResponse response = transporterAssignmentService.generateAssignment(request.maxTransporters());
        return ResponseEntity.ok(response);
    }
}
