package com.inttra.mercury.shipment.loader;

public enum ShipmentLoaderSqlStatements {

    JOIN_BOOKING_1(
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
            "booking.plor_etd as plor_estimated_time, " +
            "booking.plod_eta as plod_estimated_time, " +
            "transport.start_etd_date as departure_estimated_time, " +
            "transport.end_eta_date as arrival_estimated_time, " +
            "booking.plor_geo as plor_geo, " +
            "booking.plod_geo as plod_geo, " +
            "transport.start_geography_id as start_geography_id, " +
            "transport.end_geography_id as end_geography_id, " +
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
            "udl_company_location company " +
            "ON booking.carrier_company_id = company.source_company_location_id " +
            "where reference.reference_type_desc = 'Bill of Lading'"
    ),

    JOIN_BOOKING_2(
            "Select booking_1.*, " +
                    "geography_departure.city_un_code as departure_un_locode, " +
                    "geography_departure.city_name as departure_city_name, " +
                    "geography_departure.country_name as departure_country_name, " +
                    "geography_arrival.city_un_code as arrival_un_locode, " +
                    "geography_arrival.city_name as arrival_city_name, " +
                    "geography_arrival.country_name as arrival_country_name " +
                    "from booking_1 " +
                    "left join " +
                    "geography geography_departure " +
                    "ON booking_1.start_geography_id = geography_departure.geography_area_id " +
                    "left join " +
                    "geography geography_arrival " +
                    "ON booking_1.end_geography_id = geography_arrival.geography_area_id "
    ),

    JOIN_BOOKING_3(
            "Select booking_2.*, " +
                    "geography_plor.city_un_code as plor_un_locode, " +
                    "geography_plor.city_name as plor_city_name, " +
                    "geography_plor.country_name as plor_country_name, " +
                    "geography_plod.city_un_code as plod_un_locode, " +
                    "geography_plod.city_name as plod_city_name, " +
                    "geography_plod.country_name as plod_country_name " +
                    "from booking_2 " +
                    "left join " +
                    "geography geography_plor " +
                    "ON booking_2.plor_geo = geography_plor.geography_area_id " +
                    "left join " +
                    "geography geography_plod " +
                    "ON booking_2.plod_geo = geography_plod.geography_area_id "
    ),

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
                    "geography_plor.city_un_code as plor_un_locode, " +
                    "geography_plor.city_name as plor_city_name, " +
                    "geography_plor.country_name as plor_country_name, " +
                    "booking.plor_etd as plor_estimated_time, " +
                    "geography_plod.city_un_code as plod_un_locode, " +
                    "geography_plod.city_name as plod_city_name, " +
                    "geography_plod.country_name as plod_country_name, " +
                    "booking.plod_eta as plod_estimated_time, " +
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
                    "geography geography_plor " +
                    "ON booking.plor_geo = geography_plor.geography_area_id " +
                    "left join " +
                    "geography geography_plod " +
                    "ON booking.plod_geo = geography_plod.geography_area_id " +
                    "left join " +
                    "udl_company_location company " +
                    "ON booking.carrier_company_id = company.source_company_location_id " +
                    "where reference.reference_type_desc = 'Bill of Lading'"),

    JOIN_SI(
            "Select reference.value as bl_number, " +
            "si.original_si_id as original_si_id, " +
            "company.source_company_location_id as carrier_id, " +
            "company.company_location_name as carrier_name, " +
            "si.move_type_desc as move_type, " +
            "reference2.value as ocbn_number, " +
            "si.source_revision_date as version_date, " +
            "si.status_desc as current_status, " +
            "si.main_transport_name as transport_name, " +
            "si.transport_code as lloyds_number, " +
            "si.main_conveyance_number as conveyance_reference_number, " +
            "geography_plor.city_un_code as plor_un_locode, " +
            "geography_plor.city_name as plor_city_name, " +
            "geography_plor.country_name as plor_country_name, " +
            "geography_plod.city_un_code as plod_un_locode, " +
            "geography_plod.city_name as plod_city_name, " +
            "geography_plod.country_name as plod_country_name, " +
            "geography_departure.city_un_code as departure_un_locode, " +
            "geography_departure.city_name as departure_city_name, " +
            "geography_departure.country_name as departure_country_name, " +
            "geography_arrival.city_un_code as arrival_un_locode, " +
            "geography_arrival.city_name as arrival_city_name, " +
            "geography_arrival.country_name as arrival_country_name, " +
            "container.container_number as container_number, " +
            "container.container_profile_code as container_profile_code, " +
            "containerline.package_count as package_count, " +
            "line.package_type_description as package_type, " +
            "line.adjusted_cargo_description as description " +
            "from udl_si si " +
            "left join " +
            "udl_si_container container " +
            "ON si.udl_si_id = container.udl_si_id " +
            "left join " +
            "udl_si_container_line_item containerline " +
            "ON container.udl_si_container_id = containerline.udl_si_container_id " +
            "left join " +
            "udl_si_line_item line " +
            "ON containerline.udl_si_line_item_id = line.udl_si_line_item_id " +
            "left join " +
            "udl_si_reference reference " +
            "ON si.udl_si_id = reference.udl_si_id " +
            "left join " +
            "udl_si_reference reference2 " +
            "ON si.udl_si_id = reference2.udl_si_id " +
            "left join " +
            "geography geography_departure " +
            "ON si.main_pol_geo_id = geography_departure.geography_area_id " +
            "left join " +
            "geography geography_arrival " +
            "ON si.main_pod_geo_id = geography_arrival.geography_area_id " +
            "left join " +
            "geography geography_plor " +
            "ON si.main_plor_geo_id = geography_plor.geography_area_id " +
            "left join " +
            "geography geography_plod " +
            "ON si.main_plod_geo_id = geography_plod.geography_area_id " +
            "left join " +
            "udl_company_location company " +
            "ON si.carrier_company_id = company.source_company_location_id " +
            "where reference.reference_type_desc = 'Bill Of Lading Reference' " +
            "and reference2.reference_type_desc = 'Carrier Booking Reference'");

    private final String sql;

    ShipmentLoaderSqlStatements(String sql) {
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }
}
