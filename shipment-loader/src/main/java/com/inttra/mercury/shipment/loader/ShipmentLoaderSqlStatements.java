package com.inttra.mercury.shipment.loader;

public enum ShipmentLoaderSqlStatements {

    JOIN_BOOKING(
            "Select reference.reference_number as bl_number, " +
                    "booking.original_booking_id as original_booking_id, " +
                    "booking.booking_type as source, " +
                    "company.source_company_location_id as carrier_id, " +
                    "company.company_location_name as carrier_name, " +
                    "booking.move_type_desc as move_type, " +
                    "booking.carrier_reference as ocbn_number, " +
                    "booking.source_created_date as creation_date, " +
                    "booking.version_date as version_date, " +
                    "booking.status_desc as current_status, " +
                    "transport.stage_sequence as sequence_number, " +
                    "transport.transport_name as transport_name, " +
                    "transport.transport_identifier as lloyds_number, " +
                    "transport.conveyance_number as conveyance_reference_number, " +
                    "transport.transport_stage_type_desc as stage_type, " +
                    "transport.transport_mode_desc as mode, " +
                    "transport.transport_means_description as means, " +
                    "geography_departure.city_un_code as departure_un_locode, " +
                    "geography_departure.city_name as departure_city_name, " +
                    "geography_departure.country_name as departure_country_name, " +
                    "transport.start_etd_date as departure_estimated_time, " +
                    "geography_arrival.city_un_code as arrival_un_locode, " +
                    "geography_arrival.city_name as arrival_city_name, " +
                    "geography_arrival.country_name as arrival_country_name, " +
                    "transport.end_eta_date as arrival_estimated_time, " +
                    "container.container_number as container_number, " +
                    "container.container_profile_code as container_profile_code, " +
                    "line.package_count as package_count, " +
                    "line.package_type_description as package_type, " +
                    "line.adjusted_cargo_description as description " +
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
                    "left join " +
                    "udl_company_location company " +
                    "ON booking.carrier_company_id = company.source_company_location_id " +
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
