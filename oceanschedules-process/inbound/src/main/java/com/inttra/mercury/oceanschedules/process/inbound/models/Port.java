package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Holds a Port Object POJO
 */
@Data
@NoArgsConstructor
public class Port implements Serializable{
    private String portType;
    private String unLocCode;
    private String locationId;
    private String name;
    private String departureDate;
    private Boolean actualDepartureIndicator;
    private String arrivalDate;
    private Boolean actualArrivalIndicator;
    private List<Dates> dates;
}


