package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds hamburg sud response attributes for schedule data
 *
 */
public enum HamburgSudScheduleResponseAttribute {

    ROUTING("routing"),
    COMMERCIAL_TRANSIT_TIME("commercialTransitTime"),
    TOTAL_TRANSIT_TIME("totalTransitTime"),
    IDLE_TIME("idleTime"),
    LEG("leg"),
    FROM("from"),
    TO("to"),
    UNLOCODE("unlocode"),
    FACILITY_CODE("facilityCode"),
    FACILITY_NAME("facilityName"),
    TRANSPORT_MODE("transportMode"),
    TRANSPORT_MODE_LINER("Liner"),
    TRANSPORT_MODE_FEEDER("Feeder"),
    IS_TRANSSHIPMENT("isTransshipment"),
    DURATION_IN_DAYS("duration"),
    CARGO_CUTOFF_IN_LOCAL_TIME("cargoCutOffLT"),
    CARGO_CUTOFF_IN_UTC("cargoCutOffUTC"),
    EXPECTED_DEPARTURE_IN_LOCAL_TIME("expectedDepartureLT"),
    EXPECTED_DEPARTURE_IN_UTC("expectedDepartureUTC"),
    EXPECTED_ARRIVAL_IN_LOCAL_TIME("expectedArrivalLT"),
    EXPECTED_ARRIVAL_IN_UTC("expectedArrivalUTC"),
    CARGO_AVAILABILITY_IN_LOCAL_TIME("cargoAvailabilityLT"),
    CARGO_AVAILABILITY_IN_UTC("cargoAvailabilityUTC"),
    VESSEL("vessel"),
    NAME("name"),
    IMO_NUMBER("imo"),
    VOYAGE("voyage"),
    PRODUCTS("products"),
    EQUIPMENT_SIZE("equipmentSize"),
    EQUIPMENT_TYPE("equipmentType"),
    TARIFF_COMMODITIES("tariffCommodities"),
    SCAC("scac")
    ;
    
    private final String attribute;

    private HamburgSudScheduleResponseAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
