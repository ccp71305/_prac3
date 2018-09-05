package com.inttra.mercury.oceanschedules.process.osInitialLoad.util;

/**
 * This enum holds the different types of Ports
 */
public enum CanonicalPortType {
    PLACE_OF_DELIVERY("Place of Delivery"),
    PORT_OF_LOAD("Port of Load"),
    PLACE_OF_RECEIPT("Place of Receipt"),
    PORT_OF_DISCHARGE("Port of Discharge");

    private final String attribute;

    private CanonicalPortType(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}