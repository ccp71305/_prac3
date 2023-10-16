package com.inttra.mercury.manage.geography.model;

public class Constants {
    public static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    public static final int BATCH_SIZE_FOR_EXPORTS = 5000;
    public static final int TOTAL_SHEET = 3;
    public static final int ROW_OFFSET = 1;

    public static final long MAX_UPLOAD_FILE_SIZE = 20 * 1024 * 1024; // 20MB

    public static final String S3_BUCKET_FOLDER = "importFiles";
    public static final String ALLOWED_UPLOAD_FILE_EXTENSION = "xlsx";
    public static final String COUNTRY_SHEET_NAME = "Country";
    public static final String SUBDIVISION_SHEET_NAME = "Sub-Division";
    public static final String LOCATION_SHEET_NAME = "Location";
    public static final String GEO_MANAGEMENT_FILE_STORAGE = "GEO_MANAGEMENT_FILE_STORAGE";
    
    public static final String FAILED_REASON_DUPLICATE_DATA = "Duplicate Data";
    public static final String FAILED_REASON_DUPLICATE_DATA_MASTER_DB = "Duplicate data in master database";
    public static final String FAILED_REASON_DUPLICATE_DATA_MASTER_DB_NAME = "Duplicate data in master database - Standard Name";
    public static final String FAILED_REASON_DUPLICATE_DATA_MASTER_DB_IDENTIFIER = "Duplicate data in master database - Identifier";
    public static final String FAILED_REASON_INVALID_CHARACTER = "Standard name and(/or) Identifier is(/are) not ISO 8859-1 valid string";
    public static final String FAILED_REASON_MISSING_DATA = "Missing Data";
    public static final String FAILED_REASON_MISSING_ACTION_TYPE = "Missing action type";
    public static final String FAILED_REASON_MISSING_STANDARD_NAME = "Missing standard name";
    public static final String FAILED_REASON_INVALID_STANDARD_NAME_LENGTH = "Standard name should be %s character long.";
    public static final String FAILED_REASON_MISSING_IDENTIFIER = "Missing identifier";
    public static final String FAILED_REASON_INVALID_IDENTIFIER = "Identifier type and value should be seperated with '-' and each identifier seperated with '|'";
    public static final String FAILED_REASON_MISSING_ISOALPHA2_IDENTIFIER = "Missing ISOAlpha2 identifier";
    public static final String FAILED_REASON_MISSING_ENTITY_ID = "Missing entity id";
    public static final String FAILED_REASON_MISSING_COUNTRY_ID = "Missing country id";
    public static final String FAILED_REASON_ENTITY_NOT_FOUND = "Entity not found in Master database";
}
