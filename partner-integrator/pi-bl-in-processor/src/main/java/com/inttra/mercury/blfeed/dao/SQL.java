package com.inttra.mercury.blfeed.dao;

public class SQL {
    public final static String SI = "select si_id , original_si_id , status_id , carrier_company_id, " +
            "creator_company_id , shipment_id , si_name , creation_date , comments, declared_value, summary_id , " +
            "move_type_id , summary_id, service_type_id, date_of_issue  from si2.si where si_id = ?";

    final static String SI_REFERENCE = "select si_id, expiration_date, value, reference_type_id, " +
            "reference_id, " +
            "issuance_date, ftx_issuance_date, ftx_expiration_date from si2.si_reference where si_id = ?";

    final static String BL_COMPANY = "select company_id, company_type_id, company_name, es_company_id, " +
            "address " +
            "from " +
            " si2.bl_company where SI_ID = ?";

    final static String BL_COMPANY_CONTACT = "select company_contact_id, company_contact_type_id, " +
            "contact_name " +
            "from " +
            "si2.bl_company_contact where company_id = ?";

    final static String BL_COMPANY_COMMUNICATION = "select communication_type_id, details from " +
            "si2.bl_company_communication where company_contact_id = ?";

    final static String SI_LINE_ITEM = "select sequence, line_item_id, overall_line_item_id, parent_line_item_id, " +
            "description, package_level_type_id, " +
            "package_count, package_type_description, sli.package_type_id, cargo_description, marks_and_numbers " +
            "from si2.si_line_item sli, " +
            "si2.si_package_type ty   where si_id = ? and sli.package_type_id = ty.package_type_id";

    final static String SI_CONTAINER = "select container_id, container_profile_code, container_initial, reefer_ind, " +
            "container_number, container_supplier_type_id  from si2.SI_CONTAINER where SI_ID = ?";

    final static String SI_CONTAINER_MEA = "select container_mea_type_id, uom_category_value_id, value " +
            "from si2.si_container_mea where container_id = ?";

    final static String BL_CONTAINER_HAZMAT = "select hazmat_id, un_number, imo_class_id, proper_shipping_name, " +
            "flash_point, flash_point_uom_id, page_number, packing_group, placard, ems_number, comments from " +
            "si2.bl_container_hazmat  where container_id = ? ";

    final static String BL_DATE = "select date_type_id, date_format_id, bl_date from si2.BL_DATE where si_id = ? ";

    final static String SI_SUMMARY = "select total_container_count, total_weight, total_weight_uom_id, " +
            "total_volume, total_volume_uom_id, total_package_count " +
            "from Si2.si_summary where summary_id = ? ";

    final static String BL_PARTY_CHARGE = "select charge_id, ct.description chargetype, freight_term_type_id, amount, " +
            "currencytype.edifact_code currencycode " +
            "from si2.bl_charge blcharge, si2.si_currency_type currencytype, inttra.charge_type ct " +
            "where company_id = ? and " +
            "blcharge.currency_type_id = currencytype.currency_type_id " +
            "and ct.charge_type_id = blcharge.charge_type_id";


    final static String BL_CHARGE_LOCATION = "select ega.city_un_code uncode, bcl.sub_division_name subdivision, " +
            " bcl.city city, " +
            " bcl.country country from " +
            " si2.bl_charge_location bcl , inttra.es_geography_area ega where charge_id = ? " +
            " and bcl.geographic_area_id = ega.geography_area_id ";

    final static String BL_CHARGE_REFERENCE = "select charge_reference_type_id, value from si2.bl_charge_reference " +
            "where charge_id = ?";

    final static String SI_TRANSPORTATION = "select transportation_id , transportation_type_id, " +
            " transportation_mode_id, transport_name, " +
            " conveyance_number, transport_code, transportation_means_type_id, " +
            " transportation_means_desc, Carrier_scac_code, vessel_country_code, " +
            " transportation_service_id, transportation_service " +
            " from SI2.SI_TRANSPORTATION where si_id = ? ";

    final static String SI_TRANS_LOCATION = "select location_id, ega.city_un_code uncode , location_type_id, city, " +
            "loc.country, " +
            "sub_division_name, loc.country_name " +
            "from SI2.si_location loc , INTTRA.ES_GEOGRAPHY_AREA ega  " +
            "where transportation_id = ? " +
            "and loc.geography_area_id = ega.GEOGRAPHY_AREA_ID ";

    final static String SI_LOCATION = "select location_id, ega.city_un_code uncode , location_type_id, city, " +
            "loc.country, " +
            "sub_division_name, loc.country_name " +
            "from SI2.si_location loc , INTTRA.ES_GEOGRAPHY_AREA ega  " +
            "where si_id = ? and transportation_id is null  " +
            "and loc.geography_area_id = ega.GEOGRAPHY_AREA_ID ";

    final static String SI_LINE_ITEM_MEA = "select uom_category_value_id, line_item_mea_type_id, value " +
            "from si2.SI_LINE_ITEM_MEA where line_item_id = ?";

    final static String SI_CONTAINER_LINE_ITEM = "select container_number, " +
            " cli.container_line_item_id container_line_item_id, " +
            " cli.container_id container_id, package_count " +
            " from si2.SI_CONTAINER_LINE_ITEM cli, si2.SI_CONTAINER c where line_item_id = ? " +
            " and cli.container_id = c.container_id";

    final static String SI_CONTAINER_LINE_ITEM_MEA = "select uom_category_value_id, cont_line_item_mea_type_id, value " +
            "from si2.SI_CONTAINER_LINE_ITEM_MEA where container_line_item_id = ? ";

    final static String SI_HAZMAT = "select hazmat_id, un_number, imo_class_id, page_number, proper_shipping_name, " +
            " packing_group, flash_point, flash_point_uom_id, " +
            " placard, ems_number, comments " +
            " from si2.SI_HAZMAT where line_item_id = ? ";
    final static String SI_CONTAINER_SEAL = "select SEAL_NUMBER, SEAL_ISSUER_TYPE_ID from si2.SI_CONTAINER_SEAL " +
            " where container_id = ? ";

    final static String BL_CONTAINER_HAZMAT_CONTACT = "select hazmat_contact_id, hazmat_contact_type_id, " +
            "contact_name  from " +
            "si2.BL_CONTAINER_HAZMAT_CONTACT where hazmat_id = ?";

    final static String BL_CONT_HAZMAT_COMMUNICATION = "select communication_type_id, details from " +
            "si2.BL_CONT_HAZMAT_COMMUNICATION where " +
            "hazmat_contact_id = ? ";

    final static String SI_LINE_ITEM_REFERENCE = "select line_item_reference_type_id, value, " +
            "issuance_date, expiration_date from " +
            "si2.SI_LINE_ITEM_REFERENCE where line_item_id = ? ";

    final static String SI_CONTAINER_REFERENCE = "select container_reference_type_id, value from " +
            " SI2.SI_CONTAINER_REFERENCE where container_id = ? ";

    final static String SI_LINE_ITEM_ATTRIBUTE = "select line_item_attribute_type_id, value from " +
            " SI2.SI_LINE_ITEM_ATTRIBUTE where line_item_id = ? ";

    final static String SI_IMO_CLASS = "select edifact_code, description from si2.si_imo_class where imo_class_id = ? ";

    final static String SI_LOCATION_DATE = "select location_date_type_id, date_format_id, location_date " +
            " from SI2.SI_LOCATION_DATE where location_id = ? ";

    final static String BL_DOCUMENT_TYPE = "select bl_type_id  from SI2.BL where si_id = ?";
}
