package com.inttra.mercury.oceanschedules.process.outbound.preference;

/**
 * This class holds the names of the os outbound preferences found in subscriptions
 *
 */
public enum OceanSchedulesOutboundPreference {

    OS_OUTBOUND_CARRIERS("OS_Outbound_Carriers"),
    OSOB_FUTURE_DEPARTURE_DATE("OS_Outbound_Future_Departure_Date"),
    OSOB_FUTURE_ARRIVAL_DATE("OS_Outbound_Future_Arrival_Date");

    private final String name;

    private OceanSchedulesOutboundPreference(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
