package com.inttra.mercury.oceanschedules.process.inbound.mappers;

public enum AnsiPortTypeId {
    POL("L"),
    PLOR("R"),
    POD("D"),
    PLOD("E");
    private final String attribute;
    private AnsiPortTypeId(String attribute) { this.attribute = attribute; }
    public String getAttribute() { return attribute; }
}
