package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingContract {

    @JsonProperty
    private String inttraReferenceNumber;

    @JsonProperty
    private ServiceType serviceType;

    @JsonProperty
    private List<Reference> references = new ArrayList<>();

    @JsonProperty
    private List<TransportLeg> transportLegs = new ArrayList<>();

    @JsonProperty
    private List<Location> transactionLocations = new ArrayList<>();
}
