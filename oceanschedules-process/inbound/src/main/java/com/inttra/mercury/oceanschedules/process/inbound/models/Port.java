package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Holds a Port Object POJO
 */
@Data
@NoArgsConstructor
public class Port implements Serializable{
    private String portType;
    private String unLocCode;
    private String name;
    private String estimatedDepartureTimestamp;
    private String actualDepartureTimestamp;
    private String estimatedArrivalTimestamp;
    private String actualArrivalTimestamp;
}


