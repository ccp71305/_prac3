package com.inttra.mercury.registration.model;

public class Constants {

    public static final String LOG_MESSAGE_SUBMITTED = "Registration Submitted";
    public static final String LOG_MESSAGE_ASSIGNED_FORMAT = "Registration assigned to %s (userId-%s).";
    public static final String LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED = "InttraCompanyId %s is reserved for the registration";
    public static final String LOG_MESSAGE_COMPLIANCE_CHECK = "Compliance check performed with status : %s";
    public static final String LOG_MESSAGE_COMPANY_CREATED = "Company created successfully";
    public static final String LOG_MESSAGE_WELCOME_EMAIL_SENT = "Welcome email sent to %s";

    public static final String REG_STATUS_SUBMITTED_ON_INDEX_NAME = "REGISTRATION_STATUS_SUBMITTED_ON_INDEX";

    public static final int DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN = 60;
    public static final int MAX_ADDRESS_STREET_LENGTH = 35;

}
