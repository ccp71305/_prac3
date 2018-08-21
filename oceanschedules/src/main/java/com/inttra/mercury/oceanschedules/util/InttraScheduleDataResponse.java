package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds elastic-search response attributes for schedule data
 *
 */
public enum InttraScheduleDataResponse {

    HITS("hits"),
    SOURCE("_source"),
    CARRIER_ID("CARRIER_ID"),
    COMPANY_NAME("COMPANY_NAME"),
    SERVICE_NAME("SERVICE_NAME"),
    VESSEL_NAME("VESSEL_NAME"),
    VOYAGE_NUMBER("VOYAGE_NUMBER"),
    LLOYDS_NUMBER("LLOYDS_NUMBER"),
    ORIGIN_UNLOC_CODE("LOAD_PORT_UN_CODE"),
    DESTINATION_UNLOC_CODE("DESTINATION_PORT_UN_CODE"),
    ORIGIN_DEPARTURE_DATE("LOAD_DEPARTURE_DATE"),
    DESTINATION_ARRIVAL_DATE("DESTINATION_ARRIVAL_DATE"),
    LEGS("LEGS"),
    AGGREGATIONS("aggregations"),
    UNIQUE_CARRIER_ID("unique_carrier_id"),
    BUCKETS("buckets"),
    KEY("key")
    ;

    private final String attribute;

    private InttraScheduleDataResponse(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
