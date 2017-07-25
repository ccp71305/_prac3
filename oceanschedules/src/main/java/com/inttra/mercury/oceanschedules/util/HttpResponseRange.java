package com.inttra.mercury.oceanschedules.util;

/**
 * Enum holding http response ranges for error types
 *
 */
public enum HttpResponseRange {

    SERVER_ERROR_RANGE_BOTTOM(500),
    SERVER_ERROR_RANGE_TOP(599),
    CLIENT_ERROR_RANGE_BOTTOM(400),
    CLIENT_ERROR_RANGE_TOP(499);

    private final int value;

    private HttpResponseRange(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
