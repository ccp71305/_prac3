package com.inttra.mercury.manage.geography.model;

public class Constants {
    public static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    public static final int BATCH_SIZE_FOR_EXPORTS = 5000;
    public static final int TOTAL_SHEET = 3;
    public static final int ROW_OFFSET = 1;

    public static final long MAX_UPLOAD_FILE_SIZE = 20 * 1024 * 1024; // 20MB

    public static final String S3_BUCKET_FOLDER = "importFiles";
    public static final String S3_DOMAIN_NAME = ".s3.amazonaws.com";
    public static final String HTTPS = "https://";

    public static final String ALLOWED_UPLOAD_FILE_EXTENSION = "xlsx";
    public static final String COUNTRY_SHEET_NAME = "Country";
    public static final String SUBDIVISION_SHEET_NAME = "Sub-Division";
    public static final String LOCATION_SHEET_NAME = "Locations";
    public static final String GEO_MANAGEMENT_FILE_STORAGE = "GEO_MANAGEMENT_FILE_STORAGE";

    public static final String GSI_GEOGRAPHY_TYPE = "GSI_GEOGRAPHY_TYPE";
    public static final String GSI_GEOGRAPHY_TYPE_STATUS = "GSI_GEOGRAPHY_TYPE_STATUS";
    public static final String GSI_GEOGRAPHY_COUNTRY_ID_ACTION = "GSI_GEOGRAPHY_COUNTRY_ID_ACTION";
    public static final String GSI_GEOGRAPHY_SUBDIVISION_ID_ACTION = "GSI_GEOGRAPHY_SUBDIVISION_ID_ACTION";
    public static final String GSI_GEOGRAPHY_LOCATION_ID_ACTION = "GSI_GEOGRAPHY_LOCATION_ID_ACTION";
    public static final String GSI_GEOGRAPHY_STATUS_FILENAME = "GSI_GEOGRAPHY_STATUS_FILENAME";
    public static final String GSI_GEOGRAPHY_TYPE_FILENAME = "GSI_GEOGRAPHY_TYPE_FILENAME";
    public static final String GSI_LAST_MODIFIED_DATE = "GSI_LAST_MODIFIED_DATE";
    public static final String GSI_GEOGRAPHY_TYPE_ID = "GSI_GEOGRAPHY_TYPE_ID";

    public static final String[] COUNTRY_SHEET_COLUMN = { "CountryId", "StandardName", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"};

    public static final String[] SUBDIVISION_SHEET_COLUMN = { "SubdivisionId", "StandardName", "CountryReferenceId", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"};

    public static final String[] LOCATION_SHEET_COLUMN = { "LocationId", "StandardName", "CountryReferenceId", "SubdivisionReferenceId", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"};

    public static final String FAILED_REASON_DUPLICATE_DATA = "Duplicate Data";
    public static final String FAILED_REASON_DUPLICATE_DATA_MASTER_DB = "Duplicate data in master database";
    public static final String FAILED_REASON_MISSING_DATA = "Missing Data";
    public static final String FAILED_REASON_INVALID_DATA = "Missing Data";

    public static final String FILE_UPLOAD_SUCCESS = "File uploaded successfully";
    public static final String FILE_UPLOAD_FAILED_INVALID_FORMAT = "Uploaded file having invalid file format";
}
