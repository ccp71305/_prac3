package com.inttra.mercury.rates.spot.model.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteScheduleFull {
    @JsonProperty
    private String productId;

    @JsonProperty
    private String productSequence;

    @JsonProperty
    private Location fromLocation;

    @JsonProperty
    private Location toLocation;

    @JsonProperty
    private Vessel vessel;

    @JsonProperty
    private String voyageNumber;

    @JsonProperty
    private String transitTime;

    @JsonProperty
    private boolean fmcRegulationApplies;

    @JsonProperty
    private List<ScheduleDetail> scheduleDetails;
}
