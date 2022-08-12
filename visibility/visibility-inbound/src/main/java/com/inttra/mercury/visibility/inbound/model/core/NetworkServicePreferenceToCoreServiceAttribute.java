package com.inttra.mercury.visibility.inbound.model.core;

public enum NetworkServicePreferenceToCoreServiceAttribute {
    sendOnlyInttraBooking(15),
    isoContainerCodeToGroupCode(39),
    includeSealNumbers(80),
    includeTransactionReferences(13),
    excludedCarrierList(22);

    private final Integer serviceAttributeDefinitionId;

    NetworkServicePreferenceToCoreServiceAttribute(Integer serviceAttributeDefinitionId) {
        this.serviceAttributeDefinitionId = serviceAttributeDefinitionId;
    }

    public Integer getServiceAttributeDefinitionId() {
        return this.serviceAttributeDefinitionId;
    }
}
