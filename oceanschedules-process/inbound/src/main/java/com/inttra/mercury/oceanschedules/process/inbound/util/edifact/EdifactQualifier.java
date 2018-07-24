package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

public enum EdifactQualifier {

    NAD_CODE_QUALIFIER("CA"),
    NAD_IDENTIFICATION_CODE("160"),
    NAD_RESPONSIBLE_AGENCY_CODE("87"),
    LOC_RESPONSIBLE_AGENCY_CODE("6"),
    LLOYDS_RESPONSIBLE_AGENCY_CODE("11");

    private final String attribute;

    private EdifactQualifier(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
