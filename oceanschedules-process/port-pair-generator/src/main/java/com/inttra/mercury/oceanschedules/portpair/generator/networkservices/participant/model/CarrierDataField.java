package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

/**
 * holds values for mapping network-participant carrier data response
 *
 */
public enum CarrierDataField {

    ID("id"),
    GLOBAL_ID("globalId"),
    NAME("name"),
    IDENTIFIER("identifier"),
    IDENTIFIER_TYPE("type"),
    VALUE("value"),
    INTTRA_COMPANY_ID_TYPE("inttraCompanyId"),
    CARRIER_ID_TYPE("carrierId"),
    SCAC_CODE_TYPE("scacCode");

    private final String field;

    private CarrierDataField(String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
