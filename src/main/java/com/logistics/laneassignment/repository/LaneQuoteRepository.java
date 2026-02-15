package com.logistics.laneassignment.repository;

import com.logistics.laneassignment.model.LaneQuote;
import com.logistics.laneassignment.model.LaneQuoteId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaneQuoteRepository extends JpaRepository<LaneQuote, LaneQuoteId> {
}
