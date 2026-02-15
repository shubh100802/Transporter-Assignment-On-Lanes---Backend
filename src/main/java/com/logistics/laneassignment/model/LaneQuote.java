package com.logistics.laneassignment.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "lane_quotes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaneQuote {

    @EmbeddedId
    private LaneQuoteId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("transporterId")
    @JoinColumn(name = "transporter_id", nullable = false)
    private Transporter transporter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("laneId")
    @JoinColumn(name = "lane_id", nullable = false)
    private Lane lane;

    @Column(nullable = false)
    private Integer quote;
}
