package com.inttra.mercury.networkparticipant.model;

import lombok.Getter;

public enum NetworkParticipantAttributeType {

    RegisteredPaymentProvider("REGISTERED_PAYMENT_PROVIDER", true),
    ExcludedCountryForCarrierConnectionRule("CARRIER_CONNECTION_RULE_EXCLUDED_COUNTRY", true),
    CustomFieldForCarrierConnectionRule("CARRIER_CONNECTION_RULE_CUSTOM_FIELD", true);


    @Getter
    private String dbKey;

    @Getter
    private boolean acceptsMultipleValues;

    private NetworkParticipantAttributeType(String dbKey, boolean acceptsMultipleValues) {
        this.dbKey = dbKey;
        this.acceptsMultipleValues = acceptsMultipleValues;
    }
}
