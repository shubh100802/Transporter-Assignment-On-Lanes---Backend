package com.logistics.laneassignment.algorithm;

import com.logistics.laneassignment.model.Lane;
import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.Transporter;
import java.util.List;

public interface TransporterOptimizer {

    OptimizationResult optimize(
            List<Lane> lanes,
            List<Transporter> transporters,
            List<LaneQuote> laneQuotes,
            int maxTransporters
    );
}
