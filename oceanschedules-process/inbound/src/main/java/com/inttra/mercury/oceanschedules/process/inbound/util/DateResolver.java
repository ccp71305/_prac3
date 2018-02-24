package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds all the properties needed for a Date Resolver
 */
public enum DateResolver {
    DATE_LENGTH_UPPER_LIMIT("12"),
    DATE_LENGTH_LOWER_LIMIT("8"),
    DATE_TIME_PATTERN("yyyyMMddHHmm"),
    INTERCHANGE_DATE_TIME_PATTERN("yyMMddHHmm"),
    APPEND_TIME("0000");

    private final String attribute;

    private DateResolver(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}