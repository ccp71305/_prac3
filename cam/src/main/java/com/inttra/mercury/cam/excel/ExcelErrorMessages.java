package com.inttra.mercury.cam.excel;

public interface ExcelErrorMessages {
    String WEEK_YEAR_HEADER_INVALID = "Invalid week header format: %s";
    String CONTRACT_NUMBER_INVALID = "Invalid contract number format: %s";
    String CARRIER_SCAC_INVALID = "Carrier %s is invalid.";
    String RATE_TYPE_INVALID = "Rate type is invalid";
    String EFFECTIVE_FROM_INVALID = "Invalid effective from date format: %s";
    String EFFECTIVE_UNTIL_INVALID = "Invalid effective until date format: %s";
    String NO_TERMS = "At least one term is required.";
    String NO_ACCOUNT_ALIAS = "No account alias for NAC specified.";
}
