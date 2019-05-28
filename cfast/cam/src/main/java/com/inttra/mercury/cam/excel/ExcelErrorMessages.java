package com.inttra.mercury.cam.excel;

public interface ExcelErrorMessages {
    String NO_DATA_TO_IMPORT = "No data to import.";
    String TOO_MANY_RECORDS = "File contains %s rows. No more than %s can be imported at once.";
    String WEEK_YEAR_HEADER_INVALID = "Invalid week header format: %s";
    String CONTRACT_NUMBER_INVALID = "Invalid Contract Number format: %s";
    String CONTRACT_NOT_FOUND = "Contract is not found.";
    String CARRIER_SCAC_INVALID = "Carrier %s is invalid.";
    String RATE_TYPE_INVALID = "Rate Type must be FAK or NAC.";
    String EFFECTIVE_FROM_REQUIRED = "Effective From cannot be blank.";
    String EFFECTIVE_FROM_INVALID = "Invalid Effective From date format: %s";
    String EFFECTIVE_UNTIL_REQUIRED = "Effective Until cannot be blank.";
    String EFFECTIVE_UNTIL_INVALID = "Invalid Effective Until date format: %s";
    String NO_TERMS = "At least one contract term is required.";
    String NO_ACCOUNT_ALIAS = "Account Alias is required for an NAC contract term.";
    String CUSTOMER_NAME_BLANK = "cfast.error.customer.import.name.blank";
    String CUSTOMER_NAME_TOO_LONG = "cfast.error.customer.import.name.sizemax";
    String CUSTOMER_ALIAS_BLANK = "cfast.error.customer.import.alias.blank";
    String CUSTOMER_ALIAS_TOO_LONG = "cfast.error.customer.import.alias.sizemax";
    String ADDRESS_STREET1_BLANK = "Street Address cannot be blank.";
    String ADDRESS_STREET1_TOO_LONG = "Street Address cannot exceed %d characters.";
    String ADDRESS_STREET2_TOO_LONG = "Street Address 2 cannot exceed %d characters.";
    String ADDRESS_CITY_BLANK = "City cannot be blank.";
    String ADDRESS_CITY_TOO_LONG = "City cannot exceed %d characters.";
    String ADDRESS_STATE_BLANK = "State/Province/Municipality cannot be blank.";
    String ADDRESS_STATE_TOO_LONG = "State/Province/Municipality cannot exceed %d characters.";
    String ADDRESS_COUNTRY_BLANK = "Country cannot be blank.";
    String ADDRESS_COUNTRY_TOO_LONG = "Country cannot exceed %d characters.";
    String ADDRESS_POSTAL_CODE_TOO_LONG = "Postal Code cannot exceed %d characters.";
    String HEADQUARTERS_INVALID = "Headquarters value must be Y or N.";
    String PARENT_CUSTOMER_ALIAS_TOO_LONG = "cfast.error.customer.import.parent.alias.sizemax";
    String INVALID_CHILD_HEADQUARTER = "Global Parent Alias field must be empty when Headquarters value is Y";
    String INVALID_TRADELANE = "Invalid trade lane '%s'.";
    String UNABLE_TO_PROCESS = "Unable to process import (%s).";
    String FIELD_LENGTH_EXCEEDED ="%s length exceeds %d characters.";
}
