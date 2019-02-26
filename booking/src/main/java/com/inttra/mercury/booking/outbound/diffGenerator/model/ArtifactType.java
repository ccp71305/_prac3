package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.Getter;

public enum ArtifactType {
    EquipmentChanges("Equipment Changes"),
    TransportLegChanges("Transport Leg Changes"),
    CargoChanges("Cargo Changes");

    @Getter
    private String description;

    ArtifactType(String description) {
        this.description = description;
    }

}
