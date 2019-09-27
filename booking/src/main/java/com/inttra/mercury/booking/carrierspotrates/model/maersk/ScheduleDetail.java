package com.inttra.mercury.booking.carrierspotrates.model.maersk;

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

public class ScheduleDetail {

    @JsonProperty
    private List<Deadline> deadlines;

    @JsonProperty
    private Location fromLocation;

    @JsonProperty
    private Location toLocation;

    @JsonProperty
    private Transport transport;

    @JsonProperty
    private String serviceCode;

    @JsonProperty
    private String serviceName;
}
