package com.inttra.mercury.connections.utils;

import java.util.Arrays;
import java.util.List;

public class ConnectionsEmailConstants {

    public static final String TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL = "ConnectionRequest_CarrierEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CUSTOMER_APPROVAL_EMAIL = "ConnectionRequest_Customer_ApprovalEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CUSTOMER_ADDITIONAL_INFO_EMAIL = "ConnectionRequest_Customer_AdditionalInfoEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DECLINED_EMAIL = "ConnectionRequest_Customer_DeclinedEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DEMAPPED_EMAIL = "ConnectionRequest_Customer_DemappedEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CARRIER_REMINDER_EMAIL = "ConnectionRequest_CarrierReminderEmail";
    public static final List<String> CARRIER_CONNECTIONS_EMAIL_TEMPLATE_LIST = Arrays.asList("ConnectionRequest_CarrierEmail.json",
            "ConnectionRequest_CarrierReminderEmail.json",
            "ConnectionRequest_Customer_ApprovalEmail.json",
            "ConnectionRequest_Customer_AdditionalInfoEmail.json",
            "ConnectionRequest_Customer_DeclinedEmail.json",
            "ConnectionRequest_Customer_DemappedEmail.json");


    // Email Parameters
    public static final String CARRIER_COMPANY_NAME = "carrierCompanyName";
    public static final String CUSTOMER_COMPANY_NAME = "customerCompanyName";
    public static final String LOA_ATTACHED = "loaAttached";
    public static final String DATA_FIELDS = "dataFields";
    public static final String SERVICE_MODULES = "serviceModules";
    public static final String CUSTOMER_COUNTRY_NAME = "customerCountryName";
    public static final String CUSTOMER_COMPANY_ID = "customerInttraCompanyId";
    public static final String FROM_EMAIL_ADDRESS = "fromEmail";
    public static final String TIMES_CARRIER_NOTIFIED = "timesCarrierNotified";
    public static final String TIME_SINCE_SUBMITTED = "timeSinceSubmitted";
    public static final String CARRIER_COMMENTS = "carrierComments";
    public static final String CUSTOMER_ADDRESS = "customerAddress";
    public static final String MAPPING_STATUS_REASONS = "mappingStatusReasons";


    // Labels
    public static final String LBL_COUNTRY_NAME = "Country";
    public static final String LBL_CUSTOMER_NUMBER = "INTTRA CUSTOMER NUMBER";
    public static final String LBL_COMPANY = "Company";
    public static final String LBL_ADDRESS = "Address";
    public static final String LBL_CUSTOMER_TYPE = "Customer Type";
    public static final String LBL_GOVT_TAX_ID = "Government ID";
    public static final String LBL_CUSTOMER_COMMENTS = "Customer Comments";
    public static final String LBL_CONTACT_EMAIL = "Contact email";
    public static final String LBL_REQUESTOR_FIRST_NAME = "Requestor's First Name";
    public static final String LBL_REQUESTOR_LAST_NAME = "Requestor's Last Name";
    public static final String LBL_REQUESTOR_CONTACT_NUMBER = "Requestor's Contact Number";


}
