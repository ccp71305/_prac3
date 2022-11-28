package com.inttra.mercury.connections.utils;

import java.util.Arrays;
import java.util.List;

public class ConnectionsEmailConstants {

    public static final String TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL = "ConnectionRequest_CarrierEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CUSTOMER_APPROVAL_EMAIL = "ConnectionRequest_Customer_ApprovalEmail";
    public static final String TEMPLATE_CONNECTION_REQUEST_CARRIER_REMINDER_EMAIL = "ConnectionRequest_CarrierReminderEmail";
    public static final List<String> CARRIER_CONNECTIONS_EMAIL_TEMPLATE_LIST = Arrays.asList("ConnectionRequest_CarrierEmail.json",
            "ConnectionRequest_CarrierReminderEmail.json");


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


    // Labels
    public static final String LBL_COUNTRY_NAME = "Country Name";
    public static final String LBL_CUSTOMER_NUMBER = "INTTRA CUSTOMER NUMBER";
    public static final String LBL_COMPANY = "Company";
    public static final String LBL_ADDRESS = "Address";
    public static final String LBL_CUSTOMER_TYPE = "Customer Type";
    public static final String LBL_GOVT_TAX_ID = "Government ID";
    public static final String LBL_CUSTOMER_COMMENTS = "Customer Comments";
    public static final String LBL_CONTACT_EMAIL = "Contact email";


}
