package com.inttra.mercury.audittrail.model;

import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum EntityType {
    NetworkParticipant("NetworkParticipant"),
    Alias("Alias"),
    LocationAlias("LocationAlias"),
    ParticipantHierarchy("ParticipantHierarchy"),
    CompanyDomainWhitelist("CompanyDomainWhitelist"),
    PaymentTerms("PaymentTerms"),
    CarrierEblProviderConnection("CarrierEblProviderConnection"),
    EBLProvider("EBLProvider"),
    User("User"),
    ParticipantAddOn("ParticipantAddOn"),
    Subscription("Subscription"),
    CommercialEntity("CommercialEntity"),
    AlliancePartner("AlliancePartner");

    @Getter
    private String typeCode;

    private EntityType(String typeCode) {
        this.typeCode = typeCode;
    }

    public static EntityType fromTypeCode(String typeCode) {
        return Arrays.stream(EntityType.values())
                .filter(entityType -> typeCode.equalsIgnoreCase(entityType.getTypeCode()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Invalid entity type"));
    }

    public static Map<EntityType, List<EntityType>> CONNECTED_ENTITY_TYPES_MAP;

    static {
        CONNECTED_ENTITY_TYPES_MAP = new HashMap<>();
        CONNECTED_ENTITY_TYPES_MAP.put(NetworkParticipant, Collections.singletonList(ParticipantHierarchy));
    }

}
