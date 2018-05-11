package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class Leg implements Serializable {
    private String sequenceNumber;
    private String transportName;
    private String lloydsNumber;
    private String conveyanceReferenceNumber;
    private String stageType;
    private String mode;
    private String means;
    private Port departure;
    private Port arrival;
}
