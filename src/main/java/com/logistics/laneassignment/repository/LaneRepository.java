package com.logistics.laneassignment.repository;

import com.logistics.laneassignment.model.Lane;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaneRepository extends JpaRepository<Lane, Long> {
}
