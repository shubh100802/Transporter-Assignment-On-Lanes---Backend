package com.logistics.laneassignment.service;

import com.logistics.laneassignment.algorithm.OptimizationResult;
import com.logistics.laneassignment.algorithm.TransporterOptimizer;
import com.logistics.laneassignment.dto.TransporterAssignmentMapper;
import com.logistics.laneassignment.dto.TransporterAssignmentResponse;
import com.logistics.laneassignment.model.Lane;
import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.Transporter;
import com.logistics.laneassignment.repository.LaneQuoteRepository;
import com.logistics.laneassignment.repository.LaneRepository;
import com.logistics.laneassignment.repository.TransporterRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TransporterAssignmentService {

    private static final Logger log = LoggerFactory.getLogger(TransporterAssignmentService.class);

    private final LaneRepository laneRepository;
    private final TransporterRepository transporterRepository;
    private final LaneQuoteRepository laneQuoteRepository;
    private final TransporterOptimizer transporterOptimizer;
    private final TransporterAssignmentMapper transporterAssignmentMapper;

    public TransporterAssignmentService(
            LaneRepository laneRepository,
            TransporterRepository transporterRepository,
            LaneQuoteRepository laneQuoteRepository,
            TransporterOptimizer transporterOptimizer,
            TransporterAssignmentMapper transporterAssignmentMapper
    ) {
        this.laneRepository = laneRepository;
        this.transporterRepository = transporterRepository;
        this.laneQuoteRepository = laneQuoteRepository;
        this.transporterOptimizer = transporterOptimizer;
        this.transporterAssignmentMapper = transporterAssignmentMapper;
    }

    @Transactional
    public TransporterAssignmentResponse generateAssignment(int maxTransporters) {
        // ========== DATA FETCH ==========
        List<Lane> lanes = laneRepository.findAll();
        List<Transporter> transporters = transporterRepository.findAll();
        List<LaneQuote> laneQuotes = laneQuoteRepository.findAll();

        log.info(
                "Generating assignment for lanes={}, transporters={}, quotes={}, maxTransporters={}",
                lanes.size(),
                transporters.size(),
                laneQuotes.size(),
                maxTransporters
        );

        // ========== OPTIMIZATION ==========
        OptimizationResult optimizationResult = transporterOptimizer.optimize(
                lanes,
                transporters,
                laneQuotes,
                maxTransporters
        );

        log.info(
                "Assignment generated successfully with totalCost={} and selectedTransporters={}",
                optimizationResult.totalCost(),
                optimizationResult.selectedTransporterIds().size()
        );

        // ========== RESPONSE MAPPING ==========
        return transporterAssignmentMapper.toResponse(optimizationResult);
    }
}
