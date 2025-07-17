package com.inttra.mercury.oceanschedules.process.common.model;

/**
 * This enum holds the different types of Ports
 */
public enum PortType {
    PLACE_OF_DELIVERY("Place of Delivery"),
    PORT_OF_LOAD("Port of Load"),
    PLACE_OF_RECEIPT("Place of Receipt"),
    PORT_OF_DISCHARGE("Port of Discharge");

    private final String attribute;

    private PortType(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }

    public static PortType fromAttribute(String attribute) {
        for (PortType portType : PortType.values()) {
            if (portType.getAttribute().equalsIgnoreCase(attribute)) {
                return portType;
            }
        }
        throw new IllegalArgumentException("No matching PortType found for attribute: " + attribute);
    }
}