package com.inttra.mercury.audittrail.model;

import lombok.Getter;

import java.util.Arrays;

public enum EntityType {
    NetworkParticipant("NetworkParticipant"),
    Alias("Alias"),
    LocationAlias("LocationAlias"),
    ParticipantHierarchy("ParticipantHierarchy");

    @Getter
    private String typeCode;

    private EntityType(String typeCode) {
        this.typeCode = typeCode;
    }

    public static EntityType fromTypeCode(String typeCode) {
        return Arrays.stream(EntityType.values()).filter(entityType -> typeCode.equalsIgnoreCase(entityType.getTypeCode()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Invalid entity type"));
    }

}
