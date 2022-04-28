package com.inttra.mercury.visibility.itv.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Upsert {
    private String primaryKey;
    private String version;
    private String shipmentId;
    private String bookingNumber;
    private String billOfLading;
    private String transportMode;
    private List<GPSEvent> events;
    private Carrier carrier;
    private TransportLeg transportLeg;
    private MainParty mainParty;
    private List<Party> additionalParties;
    private Map<String, Object> attributes;
    private String sourceSystem;
    private ShipmentUnit shipmentUnit;
}
