package com.inttra.mercury.oceanschedules.process.outbound.preference;

/**
 * This class holds the names of the os outbound preferences found in subscriptions
 *
 */
public enum OceanSchedulesOutboundPreference {

    OS_OUTBOUND_CARRIERS("OS_Outbound_Carriers"),
    OSOB_FUTURE_DEPARTURE_DATE("OS_Outbound_Future_Departure_Date"),
    OSOB_FUTURE_ARRIVAL_DATE("OS_Outbound_Future_Arrival_Date"),
    OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT("OS_Outbound_Future_Departure_Date_Weeks_Out"),
    OSOB_ACCEPT_PORT_COMBINATIONS("OS_Outbound_Accept_Port_Combinations"),
    OSOB_ACCEPT_SHORTENED_SCHEDULE_ID("OS_Outbound_Accept_Shortened_Schedule_Id"),
    OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY("OS_Outbound_Accept_Single_Voyage_Number_Only");

    private final String name;

    private OceanSchedulesOutboundPreference(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
