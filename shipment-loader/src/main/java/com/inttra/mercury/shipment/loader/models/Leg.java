package com.inttra.mercury.shipment.loader.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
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
