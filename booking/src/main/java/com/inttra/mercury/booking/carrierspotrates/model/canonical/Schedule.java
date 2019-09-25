package com.inttra.mercury.booking.carrierspotrates.model.canonical;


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

public class Schedule {

    @JsonProperty
    private String fromLocation;

    @JsonProperty
    private String toLocation;

    @JsonProperty
    private String vessel;

    @JsonProperty
    private String voyageNumber;

    @JsonProperty
    private int transitTimeInDays;

    @JsonProperty
    private List<ScheduleDetail> scheduleDetails;
}
