package com.inttra.mercury.cam.excel;

import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;

public interface ExcelErrorMessages {
    String NO_DATA_TO_IMPORT = "No data to import.";
    String TOO_MANY_RECORDS = "File contains %s rows. No more than %s can be imported at once.";
    String WEEK_YEAR_HEADER_INVALID = "Invalid week header format: %s";
    String CONTRACT_NUMBER_INVALID = "Invalid Contract Number format: %s";
    String CARRIER_SCAC_INVALID = "Carrier %s is invalid.";
    String RATE_TYPE_INVALID = "Rate Type must be FAK or NAC.";
    String EFFECTIVE_FROM_INVALID = "Invalid Effective From date format: %s";
    String EFFECTIVE_UNTIL_INVALID = "Invalid Effective Until date format: %s";
    String NO_TERMS = "At least one contract term is required.";
    String NO_ACCOUNT_ALIAS = "Account Alias is required for an NAC contract term.";
    String CUSTOMER_NAME_BLANK = "Company Name cannot be blank.";
    String CUSTOMER_NAME_TOO_LONG = String.format("Company Name cannot exceed %d characters.", Customer.NAME_MAX);
    String CUSTOMER_ALIAS_BLANK = "Customer Alias cannot be blank.";
    String CUSTOMER_ALIAS_TOO_LONG = String.format("Customer Alias cannot exceed %d characters.", Customer.ALIAS_MAX);
    String ADDRESS_STREET1_BLANK = "Street Address cannot be blank.";
    String ADDRESS_STREET1_TOO_LONG = String.format("Street Address cannot exceed %d characters.", Address.STREET1_MAX);
    String ADDRESS_STREET2_TOO_LONG = String.format("Street Address 2 cannot exceed %d characters.", Address.STREET2_MAX);
    String ADDRESS_CITY_BLANK = "City cannot be blank.";
    String ADDRESS_CITY_TOO_LONG = String.format("City cannot exceed %d characters.", Address.CITY_MAX);
    String ADDRESS_STATE_BLANK = "State/Province/Municipality cannot be blank.";
    String ADDRESS_STATE_TOO_LONG = String.format("State/Province/Municipality cannot exceed %d characters.", Address.STATE_MAX);
    String ADDRESS_COUNTRY_BLANK = "Country cannot be blank.";
    String ADDRESS_COUNTRY_TOO_LONG = String.format("Country cannot exceed %d characters.", Address.COUNTRY_MAX);
    String ADDRESS_POSTAL_CODE_TOO_LONG = String.format("Postal Code cannot exceed %d characters.", Address.POSTAL_CODE_MAX);
    String HEADQUARTERS_INVALID = "Headquarters value must be Y or N.";
    String PARENT_CUSTOMER_ALIAS_TOO_LONG = String.format("Global Parent Alias cannot exceed %d characters.", Customer.ALIAS_MAX);
    String INVALID_CHILD_HEADQUARTER = "Global Parent Alias field must be empty when Headquarters value is Y";
}
