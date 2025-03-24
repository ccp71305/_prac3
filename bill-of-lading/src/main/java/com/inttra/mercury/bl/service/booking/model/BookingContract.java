package com.inttra.mercury.bl.service.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingContract {
    private static final String LOCATION_TYPE_PLACE_OF_RECEIPT = "PlaceOfReceipt";
    private static final String LOCATION_TYPE_PLACE_OF_DELIVERY = "PlaceOfDelivery";
    private static final String LOCATION_TYPE_PORT_OF_DISCHARGE = "PortOfDischarge";
    private static final String LOCATION_TYPE_PORT_OF_LOAD = "PortOfLoad";
    private static final String TRANSPORT_LEG_STAGE_MAIN_CARRIAGE = "MainCarriage";

    @NotNull
    private BookingState bookingState;
    private String carrierReferenceNumber;
    private String shipmentId;
    private String channel;
    private List<Location> transactionLocations;
    private List<Reference> references;
    private List<TransportLeg> transportLegs;

    public Optional<Location> getPlaceOfReceipt() {
        return Optional.ofNullable(transactionLocations).orElseGet(() -> Collections.emptyList()) .stream()
                .filter(location -> LOCATION_TYPE_PLACE_OF_RECEIPT.equalsIgnoreCase(location.getLocationType()))
                .findFirst();
    }

    public Optional<Location> getPlaceOfDelivery() {
        return Optional.ofNullable(transactionLocations).orElseGet(() -> Collections.emptyList()) .stream()
                .filter(location -> LOCATION_TYPE_PLACE_OF_DELIVERY.equalsIgnoreCase(location.getLocationType()))
                .findFirst();
    }

    public Optional<Location> getPortOfLoad() {
        return Optional.ofNullable(transportLegs).orElseGet(() -> Collections.emptyList()) .stream()
                .filter(transportLeg -> TRANSPORT_LEG_STAGE_MAIN_CARRIAGE.equalsIgnoreCase(transportLeg.getStage()))
                .map(TransportLeg::getStartLocation)
                .findFirst();
    }

    public Optional<Location> getPortOfDischarge() {
        return Optional.ofNullable(transportLegs).orElseGet(() -> Collections.emptyList()) .stream()
                .filter(transportLeg -> TRANSPORT_LEG_STAGE_MAIN_CARRIAGE.equalsIgnoreCase(transportLeg.getStage()))
                .map(TransportLeg::getEndLocation)
                .findFirst();
    }


}
