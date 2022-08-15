package com.inttra.mercury.visibility.inbound.model.core;

public enum NetworkServicesPreferenceToCoreServiceAttribute {
    sendOnlyInttraBooking(15),
    isoContainerCodeToGroupCode(39),
    includeSealNumbers(80),
    includeTransactionReferences(13),
    excludedCarrierList(22);

    private final Integer serviceAttributeDefinitionId;

    NetworkServicesPreferenceToCoreServiceAttribute(Integer serviceAttributeDefinitionId) {
        this.serviceAttributeDefinitionId = serviceAttributeDefinitionId;
    }

    public Integer getServiceAttributeDefinitionId() {
        return this.serviceAttributeDefinitionId;
    }
}
