package com.logistics.laneassignment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class LaneQuoteId implements Serializable {

    @Column(name = "transporter_id", nullable = false)
    private Long transporterId;

    @Column(name = "lane_id", nullable = false)
    private Long laneId;
}
