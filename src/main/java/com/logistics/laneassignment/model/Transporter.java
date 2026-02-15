package com.logistics.laneassignment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "transporters")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transporter {

    @Id
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;
}
