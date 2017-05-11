package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds servlet request properties used by the filters and resources
 * to add and extract request data
 *
 */
public enum RequestContextProperty {

    CLIENT_JWT("clientJwt"),
    USER_JWT("userJwt");

    private final String property;

    private RequestContextProperty(String property) {
        this.property = property;
    }

    public String getProperty() {
        return property;
    }
}
