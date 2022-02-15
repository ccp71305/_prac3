package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransportLeg {
    private String stage;

    private Location startLocation;

    private Location endLocation;
}
