package com.inttra.mercury.oceanschedulesloader.utility;

/**
 * holds api resource owner name values
 *
 */
public enum TimeAttribute {

    ZONE_ID_UTC("UTC"),
    ELASTIC_DATE_PATTERN("yyyy-MM-dd HH:mm:ss"),
    SCHEDULE_QUERY_DATE_RANGE_PATTERN("yyyy-MM-dd"),
    ISO_DATE_TIME_FORMAT("yyyyMMdd'T'HHmmss'Z'");

    private final String attribute;

    private TimeAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
