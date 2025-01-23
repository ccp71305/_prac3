package com.inttra.mercury.selfservicereportsengine.engine.common;

import java.text.SimpleDateFormat;

public class Constants {

    public static final String REQUEST_LOG_FORMAT = "RequestId: %s - %s";
    public static final String REQUEST_LOG_FORMAT_WITH_TIME = "RequestId: %s - %s - Time %s ms";
    public static final String REQUEST_ERROR_LOG_FORMAT = "Error: RequestId: %s - %s";

    // Name of the reports
    public static final String REPORT_BK_DETAIL = "BK_DETAIL";
    public static final String REPORT_SI_DETAIL = "SI_MGMT_WITH_CONTAINER";
    public static final String REPORT_CARRIER_BK_DETAIL = "CAR_BK_DETAIL";
    public static final String REPORT_CARRIER_SI_DETAIL = "CAR_SI_MGMT_WITH_CONTAINER";

    public static final String REPORT_BK_CONTAINER_STATUS = "CONT_STATUS";
    public static final String REPORT_CARRIER_BK_CONTAINER_STATUS = "CAR_CONT_STATUS";


    public static final String ORACLE_DB_DATETIME_FORMAT = "DD-MON-YYYY HH24:MI:SS";
    public static final String DEFAULT_PARAM_DATETIME_FORMAT = "dd-MMM-yyyy HH:mm:ss";
    public static final String REDSHIFT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String IWH_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    public static final String DEFAULT_PARAM_DATE_ONLY_FORMAT = "dd-MMM-yyyy";
    public static final String PARAM_DATE_TIME_FORMAT = "dd-MMM-yyyy HH:mm";

    public static final String SINGLE_VALUE_CLAUSE_FORMAT = "%s = %s";
    public static final String MULTI_VALUE_CLAUSE_FORMAT = "%s IN (%S)";

    public static final SimpleDateFormat DEFAULT_DATE_FORMATTER = new SimpleDateFormat(DEFAULT_PARAM_DATETIME_FORMAT);

    public static final String PARAM_VALUE_OCEAN_START_DATE = "<OCEAN_START_DATE>";
    public static final String PARAM_VALUE_OCEAN_END_DATE = "<OCEAN_END_DATE>";

    public static final int INTTRA_COMPANY_ID = 1000;

    public static final String REVISION_BATCH_SIZE = "RevisionBatchSize";

    public static final int ERROR_TEXT_MAX_LENGTH = 3000;

    public static final String PARMATER_PLACE_HOLDER_INTTRA_REF_NUM = "$INTTRA_REFERENCE_LIST";

    public static final String PARAMETER_SHEET_NAME = "Parameters";
    public static final int PARAMETERS_SHEET_INITIAL_OFFSET = 1;

    public static final String EXCEL_HEADER_FONT_STYLE = "Open Sans";
    public static final short EXCEL_HEADER_FONT_SIZE = 11;

    public static final String EXT_XLSX = "xlsx";

    public static final String REPORT_AUTO_BK_REMINDER = "AUTO_BK_REMINDER";

    public static final String ABR_REPORT_FILE_NAME = "AutoBKReminderReport";

    public static final String REPORT_DETENTION_DEMURRAGE = "DETENTION_DEMURRAGE";

    public static final String CARRIER_NAME = "carrierName";

    public static final String REGION_NAME = "regionName";

    public static final String RUN_DATE = "runDate";

    public static final String REPORT_ID = "reportId";

    public static final String REPORT_NAME = "reportName";

}
