package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

@Data
@NoArgsConstructor
public class Si implements Serializable {
    private String originalSiId;
    private String blNumber;
    private String source;
    private String carrierId;
    private String carrierName;
    private String moveType;
    private String ocbnNumber;
    private String versionDate;
    private String currentStatus;
    private SiPort placeOfReceipt;
    private SiPort placeOfDelivery;
    private Set<SiLeg> legs;
    private Set<SiContainer> containers;
}