package com.inttra.mercury.shipment.loader.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class Booking implements Serializable {
    private String id;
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
    private List<Leg> legs;
    private List<Container> containers;
    private List<Cargo> cargos;
}
