package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum hold the different types of Ports
 */
public enum PortType {

    PLACE_OF_DELIVERY("Place of Delivery"),
    PORT_OF_LOADING("Port of Loading"),
    PLACE_OF_RECEIPT("Place of Receipt"),
    PORT_OF_DISCHARGE("Port of Discharge");

    private final String attribute;

    private PortType(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}