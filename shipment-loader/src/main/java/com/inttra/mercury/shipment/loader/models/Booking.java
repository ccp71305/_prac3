package com.inttra.mercury.shipment.loader.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

@Data
@NoArgsConstructor
public class Booking implements Serializable {
    private String originalBookingId;
    private String blNumber;
    private String source;
    private String carrierId;
    private String carrierName;
    private String moveType;
    private String ocbnNumber;
    private String creationDate;
    private String versionDate;
    private String currentStatus;
    private Port placeOfReceipt;
    private Port placeOfDelivery;
    private Set<Leg> legs;
    private Set<Container> containers;
    private Set<Cargo> cargos;
}
