package com.inttra.mercury.manage.geography.model;

import java.util.Arrays;
import java.util.List;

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

    public static final List<String> COUNTRY_SHEET_COLUMN = Arrays.asList(new String[]{"CountryId", "StandardName", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"});

    public static final List<String> SUBDIVISION_SHEET_COLUMN = Arrays.asList(new String[]{ "SubdivisionId", "StandardName", "CountryReferenceId", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"});

    public static final List<String> LOCATION_SHEET_COLUMN = Arrays.asList(new String[]{ "LocationId", "StandardName", "CountryReferenceId", "SubdivisionReferenceId", "Status", "CreatedDate",
            "CreatedBy", "LastModifiedDate", "LastModifiedBy", "Identifiers", "AlternateNames", "Action"});

    public static final String FAILED_REASON_DUPLICATE_DATA = "Duplicate Data";
    public static final String FAILED_REASON_DUPLICATE_DATA_MASTER_DB = "Duplicate data in master database";
    public static final String FAILED_REASON_MISSING_DATA = "Missing Data";
    public static final String FAILED_REASON_ENTITY_NOT_FOUND = "Entity not found in Master database";
}
