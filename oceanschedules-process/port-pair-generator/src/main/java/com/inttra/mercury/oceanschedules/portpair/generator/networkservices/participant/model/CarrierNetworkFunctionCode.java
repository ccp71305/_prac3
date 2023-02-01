package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

public enum CarrierNetworkFunctionCode {
    CARRIER_VO("Carrier_VO"),
    CARRIER_NVO("Carrier_NVO");

    private final String attribute;

    private CarrierNetworkFunctionCode(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
