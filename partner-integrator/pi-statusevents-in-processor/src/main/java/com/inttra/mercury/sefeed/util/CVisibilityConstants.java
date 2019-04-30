package com.inttra.mercury.sefeed.util;

/**
 * @author sja002
 */
public class CVisibilityConstants {
    /* Query / Stored Procedure Name Constants */
    public static final String CALL_GET_SE_DETAILS = "get_se_details";
    public static final String CALL_GET_USER_DETAILS = "get_user_details";
    public static final String CALL_GET_COMPANY_DETAILS = "get_company_details";
    public static final String CALL_GET_BP_DETAILS = "get_bp_details";
    public static final String CALL_GET_SE_FEED_BY_BATCH = "get_se_feed_byBatchNumbers";
    public static final String CALL_UPDATE_SE_FEED_BY_FEED_ID = "update_se_feed_status_byFeedIds";
    public static final String CALL_UPDATE_SE_FEED_STATUS = "update_se_feed_status";
    public static final String CALL_RESET_SE_FEED_STATUS = "reset_se_feed_status";
    public static final String INTTRA_ORACLE_NUMBER_ARRAY = "INTTRA.NUMBERARRAY";

    /* Data Constants */
    public static final String STR_EMPTY_STRING = "";
    public static final String STR_DELIM_COMMA = ",";
    public static final String STR_DELIM_HYPHEN = " - ";
    public static final String STR_IN_PROCESS = "IN_PROCESS";
    public static final int SUBMITTED_STATUS = 1;
    public static final int IN_PROCESS_STATUS = 5;
    public static final int COMPLETED_STATUS = 2;
    public static final int ERROR_STATUS = 3;

    /* Cursor Names */
    public static final String STR_BK2_MATCH_DATA = "bk2_matching_data";
    public static final String STR_SI_MATCH_DATA = "si_matching_data";
    public static final String STR_USER_MATCH_DATA = "user_matching_data";
    public static final String STR_COMPANY_MATCH_DATA = "company_matching_data";
    public static final String STR_BP_MATCH_DATA = "bp_matching_data";
    public static final String STR_PARTY_MATCH_DATA = "parties_with_access";
    public static final String STR_SE_CARRIAGE_DATA = "status_event_carriage";
    public static final String STR_SE_LOC = "status_event_loc";
    public static final String STR_SE_EVENT_LOCATION = "status_event_eventlocation";
    public static final String STR_SE_EVENT_DATE = "status_event_eventdate";
    public static final String STR_SE_EVENT_REFERENCES = "status_event_eventreferences";
    public static final String STR_SE_EQUIP_SIZE_TYPE = "status_event_equipmentsizetype";
    public static final String STR_SE_EVENT_TYPE = "status_event_eventtype";
    public static final String STR_SE_REPORTING_ENTITY = "reporting_entity";
    public static final String STR_SE_FEED_CURSOR = "p_status_feed_cur";

    /* Common Column Constants */
    public static final String STR_BATCH_ID = "p_batch_param_id";
    public static final String STR_FETCH_SIZE = "p_batch_size";
    public static final String STR_TX_HDR_NUMBER = "IN_TX_SET_HDR_NUMBER";
    public static final String STR_SE_FEED_ID = "status_event_feed_id";
    public static final String STR_SE_FEED_IDS = "p_status_event_feed_id_list";
    public static final String STR_STATUS = "p_feed_status_type_id";
    public static final String ROW_COUNT = "p_update_count";
    public static final String STR_TX_ID = "tx_id";

    // STR_MASTER_DATA_MATCH
    public static final String STR_USER_ID = "user_id";
    public static final String STR_BP_ID = "bp_id";
    public static final String STR_MASTER_DATA_FEED_ID = "MASTER_DATA_FEED_ID";
    public static final String STR_MASTER_DATA_FEED_IDS = "MASTER_DATA_FEED_IDS";
    public static final String UPDATE_MASTER_FEED_BY_FEED_ID = "update_entityStatus_byfeedIds";

    public static final String CALL_GET_FEED_DETAILS = "get_master_feed_event_bySubTypeAndStatus";
    public static final String CALL_UPDATE_FEED_DETAILS = "update_master_feed_event_byEventId";
    public static final String IN_FEED_STATUS_TYPE_ID = "p_feed_status_type_id";
    public static final String IN_DATA_FEED_SUB_TYPE_ID = "p_data_feed_sub_type_id";
    public static final String IN_BATCH_SIZE = "p_batch_size";
    public static final String OUT_MASTER_FEED_CUR = "p_master_feed_cur";
    public static final String IN_MASTER_FEED_ID_LIST = "p_master_data_feed_id_list";
    public static final String IN_MASTER_FEED_STATUS_TYPE_ID = "p_feed_status_type_id";
    public static final String MASTER_RECORD_ID = "recordId";
    public static final String MASTER_FEED_EVENT_ID = "masterFeedId";
    public static final String INTTRA_NUMBER_ARRAY = "INTTRA.NUMBERARRAY";

    /**
     * The Constant BATCH_SIZE.
     */
    public static final int BATCH_SIZE = 50;

    // STR_USER_INFORMATION
    public static final String STR_USERID = "userid";
    public static final String STR_MASTER_USER_FULL_NAME = "fullname";
    public static final String STR_MASTER_USER_COMPANY_ID = "companyid";
    public static final String STR_MASTER_USER_STATUS = "status";
    public static final String STR_INTTRA_USER_ID = "inttrauserid";
    public static final String STR_INTTRA_FULL_NAME = "inttrafullname";
    public static final String STR_PRIMARY_PHONE = "officetel";
    public static final String STR_EMAIL = "email";
    public static final String STR_LANGUAGE_ID = "languageid";

    // STR_COMP_INFORMATION
    public static final String STR_MASTER_COMP_COMPANY_ID = "companyid";
    public static final String STR_MASTER_COMP_FULL_NAME = "fullname";
    public static final String STR_MASTER_COMP_LOCAL_NAME = "localname";
    public static final String STR_COMP_COUNTRY = "country";
    public static final String STR_COMP_COUNTRY_NAME = "countryname";
    public static final String STR_COMP_PARENT_COMP_ID = "parentcompanyid";
    public static final String STR_COMP_ROLE = "ROLE";
    public static final String STR_COMP_STATUS = "status";
    public static final String STR_COMP_ADDR1 = "addr1";
    public static final String STR_COMP_ADDR2 = "addr2";
    public static final String STR_COMP_ADDR3 = "addr3";
    public static final String STR_COMP_CITY_CODE = "addrcitycode";
    public static final String STR_COMP_COUNTRY_CODE = "addrctrycode";
    public static final String STR_COMP_STATE_PROV = "stateprov";
    public static final String STR_COMP_POSTAL_CODE = "postalcode";
    public static final String STR_COMP_ADDR_COUNTRY_NAME = "addrctryname";
    public static final String STR_COMP_ADDR_CITY_NAME = "addrcityname";

    // STR_BP_INFORMATION
    public static final String BP_COMPANY_ID = "companyid";
    public static final String BP_ID = "relsno";
    public static final String STR_BP_PARTNERCOMPANY_ID = "relcompanyid";
    public static final String STR_RELATION = "relation";

    // STR_BK2_MATCH_DATA
    public static final String STR_BK_SERVICE_NAME = "bk_service_name";
    public static final String STR_BK_INTTRA_REFERENCE_NUMBER = "bk_inttra_reference_number";

    // STR_SI_MATCH_DATA
    public static final String STR_SI_SERVICE_NAME = "si_service_name";
    public static final String STR_SI_INTTRA_REFERENCE_NUMBER = "si_inttra_reference_number";

    // STR_PARTY_MATCH_DATA
    public static final String STR_COMPANY_ID = "company_id";
    public static final String STR_COMPANY_NAME = "company_name";

    // STR_SE_CARRIAGE_DATA
    public static final String STR_TRANSPORT_STAGE = "transportstage";
    public static final String STR_CARRIER_SCAC = "carrierscac";
    public static final String STR_TRANSPORT_MODE = "transportmode";
    public static final String STR_VESSEL_NAME = "vesselname";
    public static final String STR_LLOYDS_CODE = "lloydscode";
    public static final String STR_VESSEL_COUNTRY_CODE_TYPE = "vesselflagcountrycodetype";
    public static final String STR_VESSEL_COUNTRY_CODE = "vesselflagcountrycodevalue";
    public static final String STR_CONVEYANCE_NUMBER = "conveyancenumber";

    // STR_SE_LOC_IDNT_LTR and STR_SE_EVENT_LOCATION
    public static final String STR_LOCATION_TYPE = "locationtype";
    public static final String STR_LOCATION_IDENTIFIER_TYPE = "locationidentifiertype";
    public static final String STR_LOCATION_IDENTIFIER = "locationidentifiervalue";
    public static final String STR_LOCATION_SYSTEM_LTR = "locationsysliteral";
    public static final String STR_LOCATION_CITY = "city";
    public static final String STR_LOCATION_NAME = "locationname";
    public static final String STR_LOCATION_COUNTRY = "Country";

    // STR_SE_LOC_DATES and STR_SE_EVENT_DATE
    public static final String STR_SE_LOC_DATE_FORMAT = "format";
    public static final String STR_SE_LOC_DATE_TYPE = "datetype";
    public static final String STR_SE_LOC_DATE_VALUE = "datevalue";

    // STR_SE_EVENT_REFERENCES
    public static final String STR_SE_REFERENCE_TYPE = "referencetype";
    public static final String STR_SE_REFERENCE_VALUE = "referencevalue";

    // STR_SE_EQUIP_SIZE_TYPE
    public static final String STR_EQUPMENT_IDENTIFIER = "equipmentidentifier";
    public static final String STR_EQUPMENT_INDICATOR = "fullindicator";
    public static final String STR_EQUPMENT_CODE_VALUE = "codevalue";
    public static final String STR_LOCATION_DESCRIPTION = "description";

    // STR_SE_EVENT_TYPE
    public static final String STR_SE_CODE_VALUE = "eventcodevalue";
    public static final String STR_SE_DESCRIPTION = "description";

    // SCHEMA VERSION
    public static final String STR_VISIBILITY_SCHEMA_VERSION = "1.0";
    public static final String INTTRA_COMPANY_ID = "INTTRACompanyID";
    public static final String SHIPPING_INSTRUCTION = "ShippingInstruction";
    public static final String INTTRA_REFERENCE = "INTTRAReference";
    public static final String BOOKING = "Booking";
    public static final String MARITIME_TRANSPORT = "MaritimeTransport";
    public static final String MAIN_CARRIAGE = "MainCarriage";
    public static final String ISO = "ISO";
    public static final String UNLOC = "UNLOC";
    public static final String INTTRA = "INTTRA";
    public static final String CONTAINER_STATUS_EVENT = "ContainerStatusEvent";
    public static final String PROVIDED_BY_CARRIER = "ProvidedByCarrier";
    public static final String CONTAINER_EVENT_LOCATION = "ContainerEventLocation";
    public static final String TRUE = "TRUE";
    public static final String BOOKING_NUMBER = "BookingNumber";
    public static final String BILL_OF_LADING_NUBER = "BillOfLadingNumber";
    public static final String EVENT_DATE_TYPE = "EventDate";
    public static final String EVENT_MESSAGE_DATE_TYPE = "MessageDate";

    public static final String CONVEYENCE_REF_DEFAULT_VALUE = "-----";
    public static final String LLOYDS_DEFAULT_VALUE = "NONE";
    public static final String CITY_JEDI_DEFAULT_VALUE = "NOT PROVIDED";

    // Geography Feed Constants
    public static final String CALL_GET_GEO_DETAILS = "get_geography_datails_byGeographyId";
    public static final String P_GEO_SNO = "p_geography_area_id";
    public static final String P_GEO_DETAILS = "p_geography_cur";
    public static final String GEO_SNO = "geosno";
    public static final String UNICODE = "uncode";
    public static final String CITY_CODE = "cityCode";
    public static final String CITY_NAME = "cityName";
    public static final String COUNTRY_CODE = "countryCode";
    public static final String COUNTRY_NAME = "countryName";
    public static final String STATE_CODE = "stateCode";
    public static final String STATE_NAME = "stateName";
    public static final String APPROVED = "approved";
    public static final String ACTIVE = "active";

}