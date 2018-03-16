package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Holds a Port Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class Port implements Serializable{
    private String portType;
    private String unLocCode;
    private Integer locationId;
    private String name;
    private LocalDateTime departureDate;
    private Boolean actualDepartureIndicator;
    private LocalDateTime arrivalDate;
    private Boolean actualArrivalIndicator;
}


