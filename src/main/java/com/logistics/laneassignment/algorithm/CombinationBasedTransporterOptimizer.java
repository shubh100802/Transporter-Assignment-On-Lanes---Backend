package com.logistics.laneassignment.algorithm;

import com.logistics.laneassignment.exception.InvalidInputException;
import com.logistics.laneassignment.model.Lane;
import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.Transporter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CombinationBasedTransporterOptimizer implements TransporterOptimizer {

    @Override
    public OptimizationResult optimize(
            List<Lane> lanes,
            List<Transporter> transporters,
            List<LaneQuote> laneQuotes,
            int maxTransporters
    ) {
        // ========== INPUT VALIDATION ==========
        validateInput(lanes, transporters, laneQuotes, maxTransporters);

        List<Lane> sortedLanes = lanes.stream()
                .sorted(Comparator.comparing(Lane::getId))
                .toList();

        // ========== QUOTE LOOKUP PREPARATION ==========
        Map<Long, Map<Long, Integer>> laneToTransporterQuotes = buildQuoteLookup(laneQuotes);
        validateLaneCoverage(sortedLanes, laneToTransporterQuotes);

        List<Long> quotedTransporterIds = extractQuotedTransporterIds(laneToTransporterQuotes.values());
        List<Long> sortedEligibleTransporterIds = quotedTransporterIds.stream()
                .sorted()
                .toList();

        // ========== COMBINATION EVALUATION ==========
        int transporterLimit = Math.min(maxTransporters, sortedEligibleTransporterIds.size());
        OptimizationResult bestResult = null;

        for (int size = 1; size <= transporterLimit; size++) {
            List<List<Long>> combinations = new ArrayList<>();
            generateCombinations(sortedEligibleTransporterIds, size, 0, new ArrayList<>(), combinations);
            for (List<Long> combination : combinations) {
                OptimizationResult currentResult = evaluateCombination(combination, sortedLanes, laneToTransporterQuotes);
                if (currentResult == null) {
                    continue;
                }
                if (isBetterResult(currentResult, bestResult)) {
                    bestResult = currentResult;
                }
            }
        }

        if (bestResult == null) {
            throw new InvalidInputException("No feasible assignment found for maxTransporters=" + maxTransporters);
        }

        return bestResult;
    }

    private void validateInput(
            List<Lane> lanes,
            List<Transporter> transporters,
            List<LaneQuote> laneQuotes,
            int maxTransporters
    ) {
        if (maxTransporters <= 0) {
            throw new InvalidInputException("maxTransporters must be greater than zero");
        }
        if (lanes == null || lanes.isEmpty()) {
            throw new InvalidInputException("No lanes available for assignment");
        }
        if (transporters == null || transporters.isEmpty()) {
            throw new InvalidInputException("No transporters available for assignment");
        }
        if (laneQuotes == null || laneQuotes.isEmpty()) {
            throw new InvalidInputException("No lane quotes available for assignment");
        }
    }

    private Map<Long, Map<Long, Integer>> buildQuoteLookup(List<LaneQuote> laneQuotes) {
        Map<Long, Map<Long, Integer>> lookup = new HashMap<>();
        for (LaneQuote laneQuote : laneQuotes) {
            Long laneId = laneQuote.getId().getLaneId();
            Long transporterId = laneQuote.getId().getTransporterId();
            int quote = laneQuote.getQuote();

            Map<Long, Integer> transporterQuotes = lookup.computeIfAbsent(laneId, ignored -> new HashMap<>());
            Integer existingQuote = transporterQuotes.get(transporterId);
            if (existingQuote == null || quote < existingQuote) {
                transporterQuotes.put(transporterId, quote);
            }
        }
        return lookup;
    }

    private void validateLaneCoverage(List<Lane> lanes, Map<Long, Map<Long, Integer>> laneToTransporterQuotes) {
        for (Lane lane : lanes) {
            Map<Long, Integer> quotes = laneToTransporterQuotes.get(lane.getId());
            if (quotes == null || quotes.isEmpty()) {
                throw new InvalidInputException("No transporter quote available for laneId=" + lane.getId());
            }
        }
    }

    private List<Long> extractQuotedTransporterIds(Collection<Map<Long, Integer>> laneQuoteMaps) {
        Set<Long> transporterIds = new HashSet<>();
        for (Map<Long, Integer> laneQuotes : laneQuoteMaps) {
            transporterIds.addAll(laneQuotes.keySet());
        }
        return new ArrayList<>(transporterIds);
    }

    private void generateCombinations(
            List<Long> transporterIds,
            int targetSize,
            int startIndex,
            List<Long> current,
            List<List<Long>> result
    ) {
        if (current.size() == targetSize) {
            result.add(List.copyOf(current));
            return;
        }

        for (int i = startIndex; i < transporterIds.size(); i++) {
            current.add(transporterIds.get(i));
            generateCombinations(transporterIds, targetSize, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    private OptimizationResult evaluateCombination(
            List<Long> selectedTransporters,
            List<Lane> sortedLanes,
            Map<Long, Map<Long, Integer>> laneToTransporterQuotes
    ) {
        long totalCost = 0;
        List<LaneAssignmentCandidate> assignments = new ArrayList<>();

        // ========== PER-LANE BEST QUOTE SELECTION ==========
        for (Lane lane : sortedLanes) {
            Long laneId = lane.getId();
            Map<Long, Integer> quotes = laneToTransporterQuotes.get(laneId);

            Long chosenTransporterId = null;
            int chosenQuote = Integer.MAX_VALUE;

            for (Long transporterId : selectedTransporters) {
                Integer quote = quotes.get(transporterId);
                if (quote == null) {
                    continue;
                }

                if (quote < chosenQuote
                        || (quote == chosenQuote
                        && (chosenTransporterId == null || transporterId < chosenTransporterId))) {
                    chosenQuote = quote;
                    chosenTransporterId = transporterId;
                }
            }

            if (chosenTransporterId == null) {
                // ========== COMBINATION REJECTED ==========
                return null;
            }

            totalCost += chosenQuote;
            assignments.add(new LaneAssignmentCandidate(laneId, chosenTransporterId, chosenQuote));
        }

        return new OptimizationResult(totalCost, List.copyOf(selectedTransporters), assignments);
    }

    private boolean isBetterResult(OptimizationResult candidate, OptimizationResult currentBest) {
        // ========== RESULT RANKING RULES ==========
        if (currentBest == null) {
            return true;
        }
        if (candidate.totalCost() != currentBest.totalCost()) {
            return candidate.totalCost() < currentBest.totalCost();
        }
        if (candidate.selectedTransporterIds().size() != currentBest.selectedTransporterIds().size()) {
            return candidate.selectedTransporterIds().size() > currentBest.selectedTransporterIds().size();
        }
        return compareLexicographically(candidate.selectedTransporterIds(), currentBest.selectedTransporterIds()) < 0;
    }

    private int compareLexicographically(List<Long> first, List<Long> second) {
        int length = Math.min(first.size(), second.size());
        for (int i = 0; i < length; i++) {
            int compare = Long.compare(first.get(i), second.get(i));
            if (compare != 0) {
                return compare;
            }
        }
        return Integer.compare(first.size(), second.size());
    }
}
