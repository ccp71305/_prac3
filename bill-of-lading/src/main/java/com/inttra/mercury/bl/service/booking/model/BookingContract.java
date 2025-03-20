package com.inttra.mercury.bl.service.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingContract {
    private String bookingState;
    private String carrierReferenceNumber;
    private String shipmentId;
    private String channel;
    private List<Location> transactionLocations;
    private List<Reference> references;
    private List<TransportLeg> transportLegs;
}
