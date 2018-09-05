package com.inttra.mercury.oceanschedules.process.inbound.util;

public enum EnrichmentProperties {

    DEFAULT_LLOYDS_NUMBER("9999999"),
    DEFAULT_VESSEL_NAME("TO BE DECIDED"),
    SERVICE_NAME_LENGTH("60");

    private final String attribute;

    private EnrichmentProperties(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}