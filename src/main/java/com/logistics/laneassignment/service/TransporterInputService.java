package com.logistics.laneassignment.service;

import com.logistics.laneassignment.dto.ApiStatusResponse;
import com.logistics.laneassignment.dto.LaneInputDto;
import com.logistics.laneassignment.dto.LaneQuoteInputDto;
import com.logistics.laneassignment.dto.TransporterInputDto;
import com.logistics.laneassignment.dto.TransporterInputRequest;
import com.logistics.laneassignment.exception.InvalidInputException;
import com.logistics.laneassignment.model.Lane;
import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.LaneQuoteId;
import com.logistics.laneassignment.model.Transporter;
import com.logistics.laneassignment.repository.LaneQuoteRepository;
import com.logistics.laneassignment.repository.LaneRepository;
import com.logistics.laneassignment.repository.TransporterRepository;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TransporterInputService {

    private static final Logger log = LoggerFactory.getLogger(TransporterInputService.class);

    private final LaneRepository laneRepository;
    private final TransporterRepository transporterRepository;
    private final LaneQuoteRepository laneQuoteRepository;

    public TransporterInputService(
            LaneRepository laneRepository,
            TransporterRepository transporterRepository,
            LaneQuoteRepository laneQuoteRepository
    ) {
        this.laneRepository = laneRepository;
        this.transporterRepository = transporterRepository;
        this.laneQuoteRepository = laneQuoteRepository;
    }

    @Transactional
    public ApiStatusResponse saveInputData(TransporterInputRequest request) {
        log.info(
                "Received input payload with lanes={} and transporters={}",
                request.lanes().size(),
                request.transporters().size()
        );

        // ========== REQUEST VALIDATION ==========
        validateNoDuplicateLaneIds(request.lanes());
        validateNoDuplicateTransporterIds(request.transporters());

        // ========== DATASET REPLACEMENT ==========
        laneQuoteRepository.deleteAllInBatch();
        transporterRepository.deleteAllInBatch();
        laneRepository.deleteAllInBatch();

        // ========== DATA PERSISTENCE ==========
        Map<Long, Lane> lanesById = upsertLanes(request.lanes());
        Map<Long, Transporter> transportersById = upsertTransporters(request.transporters());
        List<LaneQuote> laneQuotes = buildLaneQuotes(request.transporters(), lanesById, transportersById);

        laneQuoteRepository.saveAll(laneQuotes);

        log.info(
                "Input data saved successfully: lanesUpserted={}, transportersUpserted={}, quotesSaved={}",
                lanesById.size(),
                transportersById.size(),
                laneQuotes.size()
        );

        return new ApiStatusResponse("success", "Input data saved successfully.");
    }

    private Map<Long, Lane> upsertLanes(List<LaneInputDto> laneDtos) {
        List<Lane> lanesToSave = laneDtos.stream()
                .map(lane -> Lane.builder()
                        .id(lane.id())
                        .origin(lane.origin().trim())
                        .destination(lane.destination().trim())
                        .build())
                .toList();

        List<Lane> saved = laneRepository.saveAll(lanesToSave);
        Map<Long, Lane> lanesById = new HashMap<>();
        for (Lane lane : saved) {
            lanesById.put(lane.getId(), lane);
        }
        return lanesById;
    }

    private Map<Long, Transporter> upsertTransporters(List<TransporterInputDto> transporterDtos) {
        List<Transporter> transportersToSave = transporterDtos.stream()
                .map(transporter -> Transporter.builder()
                        .id(transporter.id())
                        .name(transporter.name().trim())
                        .build())
                .toList();

        List<Transporter> saved = transporterRepository.saveAll(transportersToSave);
        Map<Long, Transporter> transportersById = new HashMap<>();
        for (Transporter transporter : saved) {
            transportersById.put(transporter.getId(), transporter);
        }
        return transportersById;
    }

    private List<LaneQuote> buildLaneQuotes(
            List<TransporterInputDto> transporterDtos,
            Map<Long, Lane> lanesById,
            Map<Long, Transporter> transportersById
    ) {
        List<LaneQuote> laneQuotes = new ArrayList<>();

        // ========== QUOTE NORMALIZATION ==========
        for (TransporterInputDto transporterDto : transporterDtos) {
            Set<Long> quotedLaneIds = new HashSet<>();
            Transporter transporter = transportersById.get(transporterDto.id());

            for (LaneQuoteInputDto laneQuoteDto : transporterDto.laneQuotes()) {
                if (!quotedLaneIds.add(laneQuoteDto.laneId())) {
                    throw new InvalidInputException("Duplicate quote for laneId "
                            + laneQuoteDto.laneId()
                            + " in transporter "
                            + transporterDto.id());
                }

                Lane lane = lanesById.get(laneQuoteDto.laneId());
                if (lane == null) {
                    throw new InvalidInputException("Invalid laneId "
                            + laneQuoteDto.laneId()
                            + " in transporter "
                            + transporterDto.id());
                }

                laneQuotes.add(LaneQuote.builder()
                        .id(new LaneQuoteId(transporterDto.id(), laneQuoteDto.laneId()))
                        .transporter(transporter)
                        .lane(lane)
                        .quote(laneQuoteDto.quote())
                        .build());
            }
        }

        return laneQuotes;
    }

    private void validateNoDuplicateLaneIds(List<LaneInputDto> lanes) {
        Set<Long> laneIds = new HashSet<>();
        for (LaneInputDto lane : lanes) {
            if (!laneIds.add(lane.id())) {
                throw new InvalidInputException("Duplicate lane id found: " + lane.id());
            }
        }
    }

    private void validateNoDuplicateTransporterIds(List<TransporterInputDto> transporters) {
        Set<Long> transporterIds = new HashSet<>();
        for (TransporterInputDto transporter : transporters) {
            if (!transporterIds.add(transporter.id())) {
                throw new InvalidInputException("Duplicate transporter id found: " + transporter.id());
            }
        }
    }
}
