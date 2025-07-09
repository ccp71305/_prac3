package com.inttra.mercury.registration.model;

public class Constants {

    public static final String LOG_MESSAGE_SUBMITTED = "Registration Submitted";
    public static final String LOG_MESSAGE_ASSIGNED_FORMAT = "Registration assigned to %s (userId-%s).";
    public static final String LOG_MESSAGE_INTTRACOMPANY_ID_ASSIGNED = "InttraCompanyId %s is reserved for the registration";
    public static final String LOG_MESSAGE_COMPLIANCE_CHECK = "Compliance check performed with status : %s";
    public static final String LOG_MESSAGE_COMPANY_CREATED = "Company created successfully";
    public static final String LOG_MESSAGE_EMAIL_SENT_ERROR = "Error occurred while sending %s to email address %s: %s";
    public static final String LOG_MESSAGE_REGISTRATION_ON_HOLD = "Registration On Hold";
    public static final String LOG_MESSAGE_REGISTRATION_DECLINED = "Registration Declined";
    public static final String LOG_MESSAGE_COMPANY_APPROVED = "Company Approval Completed";
    public static final String LOG_MESSAGE_USER_CREATION_FAILED = "User Creation Failed. Error: ";
    public static final String LOG_MESSAGE_USER_CREATION_COMPLETED = "User Creation Completed. UserId: ";
    public static final String BLACKLISTED_EMAIL_ERROR = "Provided Email : %s address is blacklisted ";
    public static final String REG_STATUS_SUBMITTED_ON_INDEX_NAME = "REGISTRATION_STATUS_SUBMITTED_ON_INDEX";

    public static final int DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN = 60;

}
