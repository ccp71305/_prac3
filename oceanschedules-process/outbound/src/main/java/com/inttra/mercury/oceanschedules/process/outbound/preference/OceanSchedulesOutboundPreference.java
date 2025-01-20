package com.inttra.mercury.oceanschedules.process.outbound.preference;

/**
 * This class holds the names of the os outbound preferences found in subscriptions
 */
public enum OceanSchedulesOutboundPreference {

    OSOB_EXCLUDED_CARRIERS("OS_Outbound_Excluded_Carriers"),
    OSOB_RECEIVE_DELTA_SCHEDULES("OS_Outbound_Receive_Delta_Schedule"),
    OSOB_EXPORT_DAY_OF_THE_WEEK("OS_Outbound_Export_Day_Of_The_Week"),
    OSOB_EXPORT_TIME_TABLE("OS_Outbound_Export_Time_Table"),
    OSOB_TRANSACTIONS_PER_FILE("OS_Outbound_Transactions_Per_File"),
    OSOB_FUTURE_DEPARTURE_DATE("OS_Outbound_Future_Departure_Date"),
    OSOB_FUTURE_ARRIVAL_DATE("OS_Outbound_Future_Arrival_Date"),
    OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT("OS_Outbound_Future_Departure_Date_Weeks_Out"),
    OSOB_ACCEPT_PORT_COMBINATIONS("OS_Outbound_Accept_Port_Combinations"),
    OSOB_ACCEPT_SHORTENED_SCHEDULE_ID("OS_Outbound_Accept_Shortened_Schedule_Id"),
    OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY("OS_Outbound_Accept_Single_Voyage_Number_Only"),
    OSOB_ACCEPT_ALIAS("OS_Outbound_Accept_Alias"),
    OSOB_ACCEPT_ESTIMATED_DATE("OS_Outbound_Accept_Estimated_Date"),
    OSOB_CUSTOM_ADAPTER("OS_Outbound_Custom_Adapter"),
    OSOB_LOAD_PORT_TYPE("OS_Outbound_Load_Port_Type"),
    OSOB_DESTINATION_PORT_TYPE("OS_Outbound_Destination_Port_Type"),
    OSOB_ALLOW_BB_RR("OS_Outbound_ALLOW_BB_RR");

    private final String name;

    private OceanSchedulesOutboundPreference(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
