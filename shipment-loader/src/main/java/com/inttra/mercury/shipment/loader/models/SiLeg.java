package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class SiLeg implements Serializable {
    private String transportName;
    private String lloydsNumber;
    private String conveyanceReferenceNumber;
    private SiPort departure;
    private SiPort arrival;
}

