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

public class ScheduleDetail {
    private List<Deadline> deadlines;
    private Location fromLocation;
    private Location toLocation;
    private Transport transport;
    private String serviceCode;
    private String serviceName;
}
