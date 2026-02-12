package com.inttra.mercury.visibility.inbound.model.cargo.visibility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public enum CargoVisibilityReferenceType {

    BillOfLadingNumber("Bill of Lading Number"),
    BookingNumber("Booking Number");

    private final String description;

    CargoVisibilityReferenceType(String description) {
        this.description = description;
    }
}
