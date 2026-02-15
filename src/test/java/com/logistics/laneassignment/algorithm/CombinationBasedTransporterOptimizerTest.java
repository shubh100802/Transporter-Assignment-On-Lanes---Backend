package com.logistics.laneassignment.algorithm;

import com.logistics.laneassignment.exception.InvalidInputException;
import com.logistics.laneassignment.model.Lane;
import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.LaneQuoteId;
import com.logistics.laneassignment.model.Transporter;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CombinationBasedTransporterOptimizerTest {

    private final CombinationBasedTransporterOptimizer optimizer = new CombinationBasedTransporterOptimizer();

    @Test
    void shouldFailWhenNoLanesPresent() {
        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(List.of(), sampleTransporters(1L), sampleQuotes(1L, 1L, 100), 1)
        );

        assertEquals("No lanes available for assignment", ex.getMessage());
    }

    @Test
    void shouldFailWhenNoTransportersPresent() {
        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(sampleLanes(1L), List.of(), sampleQuotes(1L, 1L, 100), 1)
        );

        assertEquals("No transporters available for assignment", ex.getMessage());
    }

    @Test
    void shouldFailWhenNoQuotesPresent() {
        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(sampleLanes(1L), sampleTransporters(1L), List.of(), 1)
        );

        assertEquals("No lane quotes available for assignment", ex.getMessage());
    }

    @Test
    void shouldFailWhenAnyLaneHasNoQuote() {
        List<Lane> lanes = List.of(
                lane(1L),
                lane(2L)
        );
        List<Transporter> transporters = sampleTransporters(1L);
        List<LaneQuote> laneQuotes = List.of(
                quote(1L, 1L, 1000)
        );

        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(lanes, transporters, laneQuotes, 1)
        );

        assertEquals("No transporter quote available for laneId=2", ex.getMessage());
    }

    @Test
    void shouldFailWhenMaxTransportersCannotCoverAllLanes() {
        List<Lane> lanes = List.of(
                lane(1L),
                lane(2L)
        );
        List<Transporter> transporters = List.of(
                transporter(11L),
                transporter(12L)
        );
        List<LaneQuote> laneQuotes = List.of(
                quote(11L, 1L, 500),
                quote(12L, 2L, 600)
        );

        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(lanes, transporters, laneQuotes, 1)
        );

        assertEquals("No feasible assignment found for maxTransporters=1", ex.getMessage());
    }

    @Test
    void shouldReturnOptimalAssignmentForBasicCase() {
        List<Lane> lanes = List.of(
                lane(1L),
                lane(2L),
                lane(3L)
        );
        List<Transporter> transporters = List.of(
                transporter(1L),
                transporter(2L),
                transporter(3L)
        );
        List<LaneQuote> laneQuotes = List.of(
                quote(1L, 1L, 5),
                quote(1L, 2L, 5),
                quote(2L, 2L, 2),
                quote(2L, 3L, 2),
                quote(3L, 1L, 3),
                quote(3L, 3L, 9)
        );

        OptimizationResult result = optimizer.optimize(lanes, transporters, laneQuotes, 2);

        assertEquals(7, result.totalCost());
        assertEquals(List.of(2L, 3L), result.selectedTransporterIds());
        assertEquals(3, result.assignments().size());
        assertEquals(3L, result.assignments().get(0).transporterId());
        assertEquals(2L, result.assignments().get(1).transporterId());
        assertEquals(2L, result.assignments().get(2).transporterId());
    }

    @Test
    void shouldPreferLowerCostCombinationOverCoverageOnlyCombination() {
        List<Lane> lanes = List.of(
                lane(1L),
                lane(2L)
        );
        List<Transporter> transporters = List.of(
                transporter(1L),
                transporter(2L),
                transporter(3L)
        );
        List<LaneQuote> laneQuotes = List.of(
                quote(1L, 1L, 100),
                quote(1L, 2L, 100),
                quote(2L, 1L, 1),
                quote(3L, 2L, 1)
        );

        OptimizationResult result = optimizer.optimize(lanes, transporters, laneQuotes, 2);

        assertEquals(2, result.totalCost());
        assertEquals(List.of(2L, 3L), result.selectedTransporterIds());
    }

    @Test
    void shouldApplyDeterministicTieBreakWhenTotalCostMatches() {
        List<Lane> lanes = List.of(
                lane(1L),
                lane(2L)
        );
        List<Transporter> transporters = List.of(
                transporter(1L),
                transporter(2L),
                transporter(3L)
        );
        List<LaneQuote> laneQuotes = List.of(
                quote(1L, 1L, 10),
                quote(1L, 2L, 10),
                quote(2L, 1L, 10),
                quote(2L, 2L, 10),
                quote(3L, 1L, 10),
                quote(3L, 2L, 10)
        );

        OptimizationResult result = optimizer.optimize(lanes, transporters, laneQuotes, 2);

        assertEquals(20, result.totalCost());
        assertEquals(List.of(1L, 2L), result.selectedTransporterIds());
    }

    @Test
    void shouldRejectNonPositiveMaxTransporters() {
        InvalidInputException ex = assertThrows(
                InvalidInputException.class,
                () -> optimizer.optimize(sampleLanes(1L), sampleTransporters(1L), sampleQuotes(1L, 1L, 100), 0)
        );

        assertEquals("maxTransporters must be greater than zero", ex.getMessage());
    }

    private static List<Lane> sampleLanes(Long laneId) {
        return List.of(lane(laneId));
    }

    private static List<Transporter> sampleTransporters(Long transporterId) {
        return List.of(transporter(transporterId));
    }

    private static List<LaneQuote> sampleQuotes(Long transporterId, Long laneId, int quoteValue) {
        return List.of(quote(transporterId, laneId, quoteValue));
    }

    private static Lane lane(Long id) {
        Lane lane = new Lane();
        lane.setId(id);
        lane.setOrigin("Origin-" + id);
        lane.setDestination("Destination-" + id);
        return lane;
    }

    private static Transporter transporter(Long id) {
        Transporter transporter = new Transporter();
        transporter.setId(id);
        transporter.setName("Transporter-" + id);
        return transporter;
    }

    private static LaneQuote quote(Long transporterId, Long laneId, int value) {
        LaneQuote quote = new LaneQuote();
        quote.setId(new LaneQuoteId(transporterId, laneId));
        quote.setTransporter(transporter(transporterId));
        quote.setLane(lane(laneId));
        quote.setQuote(value);
        return quote;
    }
}
