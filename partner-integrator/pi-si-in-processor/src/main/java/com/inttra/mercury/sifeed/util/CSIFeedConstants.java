/**
 *
 */
package com.inttra.mercury.sifeed.util;


/**
 * @author gva002
 */
public class CSIFeedConstants {

    public static final String SENDER_ID = "INTTRA";
    public static final String SHIPPING_INSTRUCTION = "SI";
    public static final String P_SI_ID = "p_si_id";
    public static final String COMPANY_ID = "company_id";
    public static final String SIID = "siid";
    public static final String CONTAINERID = "containerid";
    public static final String REEFERID = "reeferid";
    public static final String REEFER_CHECK = "reefercheck";
    public static final String SI_TRANS_SEQUENCE = "SITransactionSequence";
    public static final String ORG_SI_ID = "original_si_id";
    public static final String SI_TYPE = "SIType";
    public static final String MSG_DATE = "MessageDate";
    public static final String PAYMENT_TERM = "PaymentTerm";
    public static final String CONTAINER_PROFILE_CODE = "container_profile_code";
    public static final String CONTAINER_INITIAL = "container_initial";
    public static final String CONTAINER_NUMBER = "container_number";
    public static final String CONTAINER_DESCRIPTION = "container_description";
    public static final String UI_DESCRIPTION = "ui_description";
    public static final String CREATIONDATE = "creationDate";
    public static final String LOCATION_LITERAL = "location_literal";
    public static final String CITY_UN_CODE = "CITY_UN_CODE";
    public static final String LOCATION_TYPE = "LOCATION_TYPE";
    public static final String CITY = "city";
    public static final String COUNTRY = "country";
    public static final String COMPANY_TYPE = "Company_type";
    public static final String ES_COMPANY_ID = "ES_COMPANY_ID";
    public static final String COMPANY_NAME = "COMPANY_NAME";
    public static final String PACKAGE_LEVEL = "PACKAGE_LEVEL";
    public static final String COUNTRY_GEO_ID = "country_geo_id";
    public static final String MSG_DATE_FORMAT = "MessageDateFormat";
    public static final String CREATIONDATE_FORMAT = "CreationDateFormat";
    public static final String CONTENT_SCHEMA_VERSION = "1.0";
    public static final String PCKG_TYPE_ID = "package_type_id";
    public static final String DESCRIPTION = "description";
    public static final String EDIFACTCODE = "edifactCode";
    public static final String ANSICODE = "ansicode";
    public static final String ANSI_CODE = "ansi_code";

    /* Cursor Names */
    public static final String P_SI_ACCESSKEY = "p_si_acceskey";
    public static final String P_SI_REEFER_IND = "p_si_reefer_ind";
    public static final String P_SI_DETAILS = "p_si_details";
    public static final String P_SI_LOCATION = "p_si_location";
    public static final String P_SI_PAYTERM_DTLS = "p_si_payterm_dtls";
    public static final String P_SI_ES_COMP_ID = "p_si_es_comp_id";
    public static final String P_SI_PACKAG_DTLS = "p_si_packag_dtls";
    public static final String P_CONTAINER_DESCRIPTION = "p_container_description";
    public static final String P_SI_CONTAINER_LOCATION = "p_si_container_location";
    public static final String CALL_GET_SI_DETAILS = "get_si_details";
    public static final String CALL_GET_SI_PKG_TYPE = "prc_get_si_pkg_typ_dtls";
    public static final String P_CUR_SI_PKG_TYP_DTLS = "p_cur_si_pkg_typ_dtls";
    public static final String P_EDI_ANSI = "p_edi_ansi";
    public static final String P_SI_VESSEL_DETAILS = "p_si_vessel_details";
    public static final String P_SI_CLAUSE = "p_si_clause";

    /* Feed builder constants */
    public static final String CONSOLIDATOR = "Consolidator";
    public static final String CONT_STUFFING_LOC = "ContainerStuffingLocation";
    public static final String START_SBRACKET = "[";
    public static final String END_SBRACKET = "]";
    public static final String EMPTY_STRING = "";
    public static final String CONS_REFERNCE_NO = "ConsigneeReferenceNumber";
    public static final String CONS_ORDER_NO = "ConsigneeOrderNumber";
    public static final String EXPRT_REG_NO = "ExportRegistryNumber";
    public static final String EXPRT_REF_NO = "ExportersReferenceNumber";
    public static final String NON_FREIGHT = "NonFreighted";
    public static final String NOT_FREIGHT = "NotFreighted";
    public static final String HOUSE_BL = "HouseBillOfLading";
    public static final String HOUSE_BILL = "HouseBill";
    public static final String SEA_WAY_BIL = "SeaWaybill";
    public static final String SEA_WAY_BILL = "SeaWayBill";
    public static final String ORIGINAL = "Original";
    public static final String SIORIGINAL = "SIOriginal";
    public static final String REPLACE = "Replace";
    public static final String SIREPLACE = "SIReplace";
    public static final String PLACEOFPAYMENT = "PlaceofPayment";
    public static final String PLACE_OF_PAYMENT = "PlaceOfPayment";
    public static final String BOL_RELEASE_OFC = "BillofLadingReleaseOffice";
    public static final String BL_RELEASE_OFC = "BLReleaseOffice";
    public static final String GOVT_ASSGND_IDNTIFIER = "GovtAssignedIdentifier";
    public static final String TAX_ID_NO = "TaxIDNumber";
    public static final String MARITIME = "Maritime";
    public static final String MARITIME_TRANS = "MaritimeTransport";
    public static final String PARTNERALIAS = "PartnerAlias";
    public static final String INTTRACMPNYID = "INTTRACompanyID";
    public static final String BL_REL_DATE = "BlReleaseDate";
    public static final String BL_DATE = "BillOfLadingDate";
    public static final String DEFAULT_EQUIPMENT_ID = "1";
    public static final String MTQ = "MTQ";
    public static final String CBM = "CBM";
    public static final String FTQ = "FTQ";
    public static final String CBF = "CBF";
    public static final String BLREL_DATE = "BLReleaseDate";
    public static final String DESTINATIONTERMINALHANDLING = "DestinationTerminalHandling";
    public static final String DESTINATIONHAULAGE = "DestinationHaulage";
    public static final String OCEANFREIGHT = "OceanFreight";
    public static final String ORIGINTERMINALHANDLING = "OriginTerminalHandling";
    public static final String ORIGINHAULAGE = "OriginHaulage";
    public static final String ALLCHARGES = "AllCharges";
    public static final String ADDITIONAL = "Additional";
    public static final String COLLECT = "Collect";
    public static final String PREPAID = "Prepaid";
    public static final String PAYABLEELSEWHERE = "PayableElsewhere";
    public static final String THIRDPARTYTOPAY = "ThirdPartyToPay";
    public static final String TARGET_FORMAT = "yyyyMMddHHmmss";
    public static final String SOURCE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String CITY_NAME = "city_name";
    public static final String CHARGETYPE = "ChargeType";
    public static final String UNLOC = "UNLOC";
    public static final String EXPORT_LICENSE_NUMBER = "EXPORT_LICENSE_NUMBER";
    public static final String LETTER_OF_CREDIT_NUMBER = "LETTER_OF_CREDIT_NUMBER";
    public static final String COUNTRYCODE = "countrycode";
    public static final String LLOYDSCODE = "lloydscode";
    public static final String HOUSEBILLNUMBER = "HouseBillNumber";
    public static final String BOOKINGNUMBER = "BookingNumber";
    public static final String TRUE = "true";
    public static final String FALSE = "false";
    public static final String SID_VALUE = "0";
    public static final String DEFAULT_DESCRIPTION = "default_description";
    public static final String NONE = "NONE";
    public static final String COUNTRY_UN_CODE = "country_un_code";
    public static final String GEOGRAPHY_AREA_ID = "geography_area_id";

    // Report Details Elements
    public static final String DATA_SOURCE = "dataSource";
    public static final String SHIPMENT_ID = "shipmentId";
    public static final String ISSUE_DATETIME = "issueDatetime";
    public static final String ISSUE_DATETIME_FORMAT = "issueDatetimeFormat";
    public static final String ROUTING_INSTRUCTIONS = "routingInstructions";
    public static final String CREATION_METHOD = "creationMethod";
    public static final String TRANSACTION_VERSION = "transactionVersion";
    public static final String PRODUCT_VERSION = "productVersion";
    public static final String TRANSACTION_FORMAT = "transactionFormat";
    public static final String TRANSACTION_FORMAT_VERSION = "transactionFormatVersion";
    public static final String SUBSCRIPTION_DETAILS_ID = "subscriptionDetailId";
    public static final String SUBSCRIPTION_DETAILS_COMPANY_ID = "subscriptionDetailInttraCompanyId";
    public static final String SUBSCRIPTION_DETAILS_COMPANY_NAME = "subscriptionDetailInttraCompanyName";
    public static final String SUBSCRIPTION_DETAILS_SENDER_DETAIL = "subscriptionDetailSenderDetail";
    public static final String SUBSCRIPTION_DETAILS_SENDER_EDIID = "subscriptionDetailSenderEdiId";

}
