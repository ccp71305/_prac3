package com.inttra.mercury.booking.outbound.diffGenerator.model;

import lombok.Getter;

public enum ArtifactType {
    EquipmentChanges("CONTAINER"),
    TransportLegChanges("TRANSPORT PLAN"),
    CargoChanges("CARGO");

    @Getter
    private String description;

    ArtifactType(String description) {
        this.description = description;
    }

}
