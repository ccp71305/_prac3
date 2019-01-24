package com.inttra.mercury.oceanschedules.util;

/**
 * holds api resource owner name values
 */
public enum TimeAttribute {

    ZONE_ID_UTC("UTC"),
    SCHEDULE_DATE_PATTERN("yyyy-MM-dd HH:mm:ss.S"),
    WECC_LINES_REQUEST_DATE_PATTERN("yyyy-MM-dd"),
    WEC_LINES_SCHEDULE_DATE_PATTERN("yyyy-MM-dd HH:mm:ss"),
    SPIL_SCHEDULE_DATE_PATTERN("dd/MM/yyyy HH:mm"),
    HAMBURG_SUD_DATE_PATTERN("yyyy-MM-dd'T'HH:mm:ss'Z'"),
    MARFRET_REQUEST_DATE_PATTERN("yyyy-MM-dd"),
    MARFRET_SCHEDULE_DATE_PATTERN("yyyy-MM-dd HH:mm:ss"),
    SCHEDULE_QUERY_DATE_RANGE_PATTERN("yyyy-MM-dd"),
    NANO_SECOND_END_OF_DAY("86399999999999"),
    ISO_DATE_TIME_FORMAT("yyyyMMdd'T'HHmmss'Z'");

    private final String attribute;

    private TimeAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
