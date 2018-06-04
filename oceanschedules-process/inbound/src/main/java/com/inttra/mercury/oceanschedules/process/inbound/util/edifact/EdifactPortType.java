package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum hold the different types of Ports
 */
public enum EdifactPortType {

    PLACE_OF_DELIVERY("7"),
    PORT_OF_LOADING("9"),
    PLACE_OF_RECEIPT("88"),
    PORT_OF_DISCHARGE("11");

    private final String attribute;

    private EdifactPortType(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}