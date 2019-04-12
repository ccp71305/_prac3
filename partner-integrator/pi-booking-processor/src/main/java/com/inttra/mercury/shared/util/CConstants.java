package com.inttra.mercury.shared.util;

public final class CConstants {
    public static final int UOM_CATEGORY_TEMPERATURE                        = 1;
    public static final int UOM_CATEGORY_WEIGHT                             = 2;
    public static final int UOM_CATEGORY_VOLUME                             = 3;
    public static final int UOM_CATEGORY_AIR_FLOW                           = 4;

    public static final int UOM_TEMP_CENTIGRADE                             = 1;
    public static final int UOM_TEMP_FAHRENHITE                             = 2;
    public static final int UOM_WEIGHT_KILOGRAM                             = 3;
    public static final int UOM_WEIGHT_POUND                                = 4;
    public static final int UOM_VOLUME_CUBIC_METER                          = 5;
    public static final int UOM_VOLUME_CUBIC_FEET                           = 6;
    public static final int UOM_AIRFLOW_CUBIC_METERS_PER_HOUR               = 7;

    public static final int UOM_CLASSIFICATION_METRIC                       = 1;
    public static final int UOM_CLASSIFICATION_IMPERIAL                     = 2;

    public static final int TRANSACTION_DIRECTION_INBOUND                   = 1;
    public static final int TRANSACTION_DIRECTION_OUTBOUND                  = 2;

    public static final int TRANSACTION_TYPE_WEBBL_LINK_INBOUND             = 1;
    public static final int TRANSACTION_TYPE_SI_LINK_INBOUND                = 2;
    public static final int TRANSACTION_TYPE_SI_EMAIL_INBOUND               = 4;
    public static final int TRANSACTION_TYPE_SI_LINK_OUTBOUND               = 6;
    public static final int TRANSACTION_TYPE_SI_SOAP_INBOUND                = 13;
    public static final int TRANSACTION_TYPE_SI_EMAIL_ATTACHMENT_INBOUND    = 14;
    public static final int TRANSACTION_TYPE_SCHED_CARRIER_INBOUND          = 15;
    public static final int TRANSACTION_TYPE_SCHED_CUSTOMER_OUTBOUND        = 16;
    public static final int TRANSACTION_TYPE_SCHED_ADMIN_EMAIL              = 17;

    public static final int XLOG_STATUS_SUCCESS             = 0;

    public static final int PROCESS_TYPE_FTP_PROCESSOR          = 1;
    public static final int PROCESS_TYPE_MESSAGE_PARSER         = 2;
    public static final int PROCESS_TYPE_MESSAGE_ARCHIVER       = 3;
    public static final int PROCESS_TYPE_MESSAGE_IDENTIFIER     = 4;
    public static final int PROCESS_TYPE_OUTBOUND_PROCESSOR     = 5;
    public static final int PROCESS_TYPE_MESSAGE_BUILDER        = 6;
    public static final int PROCESS_TYPE_POP3_PROCESSOR         = 7;
    public static final int PROCESS_TYPE_SOAP_PROCESSOR         = 8;
    public static final int PROCESS_TYPE_JEDI_SOCKET_PROCESSOR  = 9;

    public static final int SERVICE_ROLE_WEBBL_CARRIER      = 1;
    public static final int SERVICE_ROLE_WEBBL_CUSTOMER     = 2;
    public static final int SERVICE_ROLE_SI_CUSTOMER        = 6;
    public static final int SERVICE_ROLE_SI_CARRIER         = 5;
    public static final int SERVICE_ROLE_FONTERRA_CUSTOMER  = 23;
    public static final int SERVICE_ROLE_FONTERRA_CARRIER   = 24;
    public static final int SERVICE_ROLE_EAGLE_CUSTOMER     = 26;
    public static final int SERVICE_ROLE_EAGLE_CARRIER      = 27;
    public static final int SERVICE_ROLE_SCHED_CUSTOMER     = 30;
    public static final int SERVICE_ROLE_SCHED_CARRIER      = 31;
    public static final int SERVICE_ROLE_SCHED_ADMIN        = 32;

    public static final int SERVICE_SI                      = 2;
    public static final int SERVICE_WEBBL                   = 3;
    public static final int SERVICE_SCHEDULE                = 4;
    public static final int SERVICE_FONTERRA_SCH            = 10;
    public static final int SERVICE_EAGLE                   = 11;

    public static final int INTERFACE_UI                    = 1;
    public static final int INTERFACE_EDI                   = 2;
    public static final int INTERFACE_EMAIL                 = 3;
    public static final int INTERFACE_WEB_SERVICE           = 4;

    public static final int SI_STATUS_ORIGINAL              = 1;
    public static final int SI_STATUS_AMMENDED              = 2;

    public static final int TRANSACTION_VERSION_SI_LINK_IN_IFTMIN_1_2       = 2;
    public static final int TRANSACTION_VERSION_SI_LINK_IN_304_1_1          = 3;

    public static final int TRANSACTION_VERSION_SI_LINK_IN_IFTMIN_1_2B_335  = 17;
    public static final int TRANSACTION_VERSION_SI_LINK_IN_IFTMIN_1_2B_340  = 18;

    public static final int TRANSACTION_VERSION_SI_LINK_OUT_IFTMIN_1_2      = 6;
    public static final int TRANSACTION_VERSION_SI_LINK_OUT_IFTMIN_1_2A     = 23;
    public static final int TRANSACTION_VERSION_SI_LINK_OUT_304_1_1         = 7;

    public static final int TRANSACTION_VERSION_SI_LINK_OUT_IFTMIN_1_2B_335 = 19;
    public static final int TRANSACTION_VERSION_SI_LINK_OUT_IFTMIN_1_2B_340 = 20;

    public static final int TRANSACTION_VERSION_DSI_EMAIL_1_2               = 14;
    public static final int TRANSACTION_VERSION_DSI_EMAIL_1_3               = 22;

    public static final int TRANSACTION_VERSION_DSI_SOAP_1_2                = 13;
    public static final int TRANSACTION_VERSION_DSI_SOAP_1_3                = 21;

    public static final int PACKAGE_LEVEL_TYPE_OUTER                        = 1;
    public static final int PACKAGE_LEVEL_TYPE_INNER                        = 2;
    public static final int PACKAGE_LEVEL_TYPE_INNER_INNER                  = 3;

    public static final int TRANSPORTATION_TYPE_MAIN_CARRIAGE               = 2;

    public static final int TRANSPORTATION_MODE_MARITIME                    = 1;

    public static final int SI_REFERENCE_TYPE_LETTER_OF_CREDIT              = 10;
    public static final int SI_REFERENCE_TYPE_BOOKING_NUMBER                = 4;
    public static final int SI_REFERENCE_TYPE_SHIPPER                       = 2;

    public static final int SI_LOCATION_TYPE_PORT_OF_LOAD                   = 3;
    public static final int SI_LOCATION_TYPE_PORT_OF_DISCHARGE              = 1;
    public static final int SI_LOCATION_TYPE_BL_RELEASE_OFFICE              = 6;

    public static final int SI_ACT_LOCATION_TYPE_PLACE_OF_ISSUE             = 6;

    public static final int SI_SERVICE_TYPE_LCL                             = 2;
    public static final int SI_SERVICE_TYPE_FL                              = 1;

    public static final int SI_COMMUNICATION_TYPE_EMAIL                     = 3;

    public static final int SI_COMPANY_TYPE_TO_ORDER                        = 10;
    public static final int SI_COMPANY_TYPE_CONSIGNEE                       = 4;
    public static final int SI_COMPANY_TYPE_SHIP_TO                         = 13;
    public static final int SI_COMPANY_TYPE_NOTIFY                          = 6;
    public static final int SI_COMPANY_TYPE_SHIPPER                         = 3;

    public static final int SI_DOCUMENT_TYPE_ORIGINAL                       = 1;
    public static final int SI_DOCUMENT_TYPE_COPY                           = 2;
    public static final int SI_DOCUMENT_TYPE_SEAWAY                         = 3;
    public static final int SI_DOCUMENT_TYPE_HOUSEBILL                      = 4;

    public static final int SI_ACT_DOCUMENT_TYPE_FREIGHTED_ORIGINAL         = 1;
    public static final int SI_ACT_DOCUMENT_TYPE_FREIGHTED_NON_NEGOTIABLE   = 2;
    public static final int SI_ACT_DOCUMENT_TYPE_FREIGHTED_SEAWAY           = 3;
    public static final int SI_ACT_DOCUMENT_TYPE_NON_FREIGHTED_ORIGINAL     = 4;
    public static final int SI_ACT_DOCUMENT_TYPE_NON_FREIGHTED_NON_NEGOTIABLE   = 5;
    public static final int SI_ACT_DOCUMENT_TYPE_NON_FREIGHTED_SEAWAY       = 6;

    public static final int SI_CHARGE_TYPE_ALL                              = 6;

    public static final int SI_MOVE_TYPE_PORT_TO_PORT                       = 1;
    public static final int SI_MOVE_TYPE_DOOR_TO_PORT                       = 2;
    public static final int SI_MOVE_TYPE_PORT_TO_DOOR                       = 3;
    public static final int SI_MOVE_TYPE_DOOR_TO_DOOR                       = 4;

    public static final int SI_LINE_ITEM_MEA_TYPE_GROSS_WEIGHT              = 1;
    public static final int SI_LINE_ITEM_MEA_TYPE_GROSS_VOLUME              = 2;

    public static final int SERVICE_ATTRIBUTE_COLLAPSE_LINE_ITEMS           = 3;
    public static final int SERVICE_ATTRIBUTE_SKIP_STATUS_VALIDATION        = 4;
    public static final int SERVICE_ATTRIBUTE_REJECT_TRANSACTION            = 6;
    public static final int SERVICE_ATTRIBUTE_ERROR_PUSH_NOTIFICATION       = 14;

    public static final int SERVICE_ATTRIBUTE_DERIVE_LOCATION_DESCRIPTION   = 18;
    public static final int SERVICE_ATTRIBUTE_DERIVE_PACKAGE_DESCRIPTION    = 19;
    public static final int SERVICE_ATTRIBUTE_DERIVE_CONTAINER_DESCRIPTION  = 20;
    public static final int SERVICE_ATTRIBUTE_DERIVE_CONTAINER_CODE         = 21;


    public static final int INTERFACE_ATTR_TYPE_COMPANY                  = 1;
    public static final int INTERFACE_ATTR_TYPE_BUSINESS_PARTNER         = 2;
    public static final int INTERFACE_ATTR_TYPE_BUSINESS_PARTNER_DEFAULT = 3;

    public static final int SUBSCRIPTION_TYPE_REGULAR                    = 1;
    public static final int SUBSCRIPTION_TYPE_PUSH                       = 2;

    public static final int ENTITY_TYPE_COMPANY                          = 2;
    public static final int ENTITY_TYPE_XLOG                             = 13;
    public static final int ENTITY_TYPE_SHIPPING_INSTRUCTION             = 4;


    public static final int EVENT_TYPE_SI_LINK_ERROR                     = 12;
    public static final int EVENT_TYPE_SI_LINK_SUBMITTED                 = 6;
    public static final int EVENT_TYPE_SI_ACT_SUBMITTED                  = 2;
    public static final int EVENT_TYPE_DSI_ERROR                         = 26;


    public static final int MESSAGE_FORMAT_SYSTEM_DEFINED                = 1;
    public static final int MESSAGE_FORMAT_EDIFACT                       = 3;
    public static final int MESSAGE_FORMAT_PDF                           = 6;

    public  static final String VAR_SENDER = "${SENDER}";

    public static final int IDENTIFIER_TYPE_FILE                        = 1;
    public static final int IDENTIFIER_TYPE_DB                          = 2;
    public static final int IDENTIFIER_TYPE_MIME_MESSAGE                = 3;
    public static final int IDENTIFIER_TYPE_WEB_SERVICE                 = 4;
    public static final int IDENTIFIER_TYPE_MIME_PART                   = 5;
    public static final int IDENTIFIER_TYPE_USERID                      = 6;


    public static final int XLOG_ATTRIBUTE_TYPE_CONTROL_NUMBER          = 1;
    public static final int XLOG_ATTRIBUTE_TYPE_CONTACT_EMAIL           = 2;
    public static final int XLOG_ATTRIBUTE_TYPE_OCBN                    = 3;


    public static final int NOTIFICATION_STATUS_AVAILABLE               = 1;
    public static final int NOTIFICATION_STATUS_PROCESSING              = 2;
    public static final int NOTIFICATION_STATUS_COMPLETE                = 3;
    public static final int NOTIFICATION_STATUS_FAILED                  = 4;

    public static final int NOTIFICATION_TYPE_SI                        = 6;
    public static final int NOTIFICATION_TYPE_SI_ACT                    = 2;

    public static final int ACTIVITY_TYPE_REQUESTOR                     = 1;
    
    public static final String XLOG_ID = "xid";
    
    //Added for VARRAY provisioning in Gen2
    public static final String[] VARRAY_COLUMN_NAMES = {"INDEX", "VALUE"};
    
}
