package com.inttra.mercury.oceanschedules.util;

public enum InttraScheduleLegResponse {
    CARRIER_ID("carrier_id"),
    COMPANY_NAME("company_name"),
    SERVICE_NAME("service_name"),
    VESSEL_NAME("vessel_name"),
    VOYAGE_NUMBER("voyage_number"),
    LLOYDS_NUMBER("lloyds_number"),
    LOAD_PORT_UNCODE("load_port_un_code"),
    DESTINATION_PORT_UNCODE("destination_port_un_code"),
    LOAD_DEPARTURE_DATE("load_departure_date"),
    DESTINATION_ARRIVAL_DATE("destination_arrival_date"),
    SEQUENCE("sequence"),
    ;

    private final String attribute;

    private InttraScheduleLegResponse(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
