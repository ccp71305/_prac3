package com.inttra.mercury.booking.carrierspotrates.model.maersk;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private List<ScheduleDetail> scheduleDetails;

}
