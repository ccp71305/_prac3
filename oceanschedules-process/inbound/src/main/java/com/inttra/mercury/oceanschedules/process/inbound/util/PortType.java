package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds the different types of Ports
 */
public enum PortType {
    ORIGIN_PORT("OriginPort"),
    DESTINATION_PORT("DestinationPort");

    private final String attribute;

    private PortType(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}