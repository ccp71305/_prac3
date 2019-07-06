package com.inttra.mercury.oceanschedules.util;

/**
 * Enumerates field names to be used by the enrichment process
 * Field names for location groups - (nearby and alternate)
 * Field names for resolved Geography objects (origin and destination)
 */
public enum ScheduleSearchEnrichmentFields {
    NEARBY_UNLOC_LIST("nearbyPortsList"),
    ALTERNATE_UNLOC_LIST("alternateCodesList"),
    ORIGIN_GEOGRAPHY("originGeography"),
    DESTINATION_GEOGRAPHY("destinationGeography"),
    API_CARRIER_MAP("apiCarrierDataMap"),
    EDI_CARRIER_MAP("ediCarrierDataMap"),
    ORIGIN_UNLOC_SET("originUnlocSet"),
    DESTINATION_UNLOC_SET("destinationUnlocSet")
    ;

    private final String attribute;

    private ScheduleSearchEnrichmentFields(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
