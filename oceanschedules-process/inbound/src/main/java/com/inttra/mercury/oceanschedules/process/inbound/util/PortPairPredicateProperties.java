package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds the PortPair Predicate Properties
 */
public enum PortPairPredicateProperties {
    DATE_UPPER_LIMIT("90"),
    HOUR_LOWER_LIMIT("5");

    private final String attribute;

    private PortPairPredicateProperties(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
