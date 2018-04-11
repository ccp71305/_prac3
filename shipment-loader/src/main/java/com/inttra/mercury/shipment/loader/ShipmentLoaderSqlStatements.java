package com.inttra.mercury.shipment.loader;

public enum ShipmentLoaderSqlStatements {

    JOIN_BOOKING_TRANSPORTATION(
            "Select reference.reference_number, " +
                    "booking.booking_type, " +
                    "booking.move_type_desc, " +
                    "booking.carrier_reference, " +
                    "booking.source_created_date, " +
                    "booking.version_date, " +
                    "booking.status_desc, " +
                    "transport.stage_sequence, " +
                    "transport.transport_name, " +
                    "transport.transport_identifier, " +
                    "transport.conveyance_number, " +
                    "transport.transport_stage_type_desc, " +
                    "transport.transport_mode_desc, " +
                    "transport.transport_means_description, " +
                    "geography_departure.city_un_locode, " +
                    "geography_departure.city_name, " +
                    "geography_departure.country_name, " +
                    "transport.start_etd_date, " +
                    "geography_arrival.city_un_locode, " +
                    "geography_arrival.city_name, " +
                    "geography_arrival.country_name, " +
                    "transport.end_eta_date, " +
                    "container.container_number, " +
                    "container.container_profile_code, " +
                    "line.package_count, " +
                    "line.package_type_description, " +
                    "line.adjusted_cargo_description " +
                    "from udl_booking booking " +
                    "left join " +
                    "udl_booking_transportation transport " +
                    "ON booking.udl_booking_id = transport.udl_booking_id " +
                    "left join " +
                    "udl_booking_container_group container " +
                    "ON booking.udl_booking_id = container.udl_booking_id " +
                    "left join " +
                    "udl_booking_line_item line " +
                    "ON booking.udl_booking_id = line.udl_booking_id " +
                    "left join " +
                    "udl_booking_reference reference " +
                    "ON booking.udl_booking_id = reference.udl_booking_id " +
                    "left join " +
                    "geography geography_departure " +
                    "ON transport.start_geography_id = geography_departure.geography_area_id " +
                    "left join " +
                    "geography geography_arrival " +
                    "ON transport.end_geography_id = geography_arrival.geography_area_id " +
                    "where reference.reference_type_desc = 'Bill of Lading'"),

    DISTINCT_BOOKING_TRANSPORTATION(
            "Select carrier_reference, " +
                    "version_date, " +
                    "transport_name " +
                    "from " +
                    "(Select carrier_reference, version_date, transport_name, row_number() over " +
                    "(partition by carrier_reference order by version_date) as rn from booking_booking_transportation) s where s.rn = 1"
    );

    private final String sql;

    ShipmentLoaderSqlStatements(String sql) {
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }
}
