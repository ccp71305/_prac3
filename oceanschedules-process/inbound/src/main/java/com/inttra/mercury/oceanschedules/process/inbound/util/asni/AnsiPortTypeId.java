package com.inttra.mercury.oceanschedules.process.inbound.util.asni;

public enum AnsiPortTypeId {
    PORT_OF_LOAD("L"),
    PLACE_OF_RECEIPT("R"),
    PORT_OF_DISCHARGE("D"),
    PLACE_OF_DELIVERY("E");
    private final String attribute;
    private AnsiPortTypeId(String attribute) { this.attribute = attribute; }
    public String getAttribute() { return attribute; }
}
