package com.logistics.laneassignment.repository;

import com.logistics.laneassignment.model.Transporter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransporterRepository extends JpaRepository<Transporter, Long> {
}
