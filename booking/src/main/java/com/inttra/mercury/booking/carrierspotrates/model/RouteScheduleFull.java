package com.inttra.mercury.booking.carrierspotrates.model;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class RouteScheduleFull {

    private String productId;
    private String productSequence;
    private Location fromLocation;
    private Location toLocation;
    private Vessel vessel;
    private String voyageNumber;
    private String transitTime;
    private List<ScheduleDetail> scheduleDetails;

}
