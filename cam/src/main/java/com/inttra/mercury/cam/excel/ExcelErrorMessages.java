package com.inttra.mercury.cam.excel;

import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;

public interface ExcelErrorMessages {
    String WEEK_YEAR_HEADER_INVALID = "Invalid week header format: %s";
    String CONTRACT_NUMBER_INVALID = "Invalid contract number format: %s";
    String CARRIER_SCAC_INVALID = "Carrier %s is invalid.";
    String RATE_TYPE_INVALID = "Rate type is invalid";
    String EFFECTIVE_FROM_INVALID = "Invalid effective from date format: %s";
    String EFFECTIVE_UNTIL_INVALID = "Invalid effective until date format: %s";
    String NO_COMMITMENTS = "At least one commitment is required.";
    String NO_ACCOUNT_ALIAS = "No account alias for NAC specified.";
    String CUSTOMER_NAME_BLANK = "Customer company name cannot be blank.";
    String CUSTOMER_NAME_TOO_LONG = String.format("Customer company name cannot exceed size of %d.", Customer.NAME_MAX);
    String CUSTOMER_ALIAS_BLANK = "Customer alias cannot be blank.";
    String CUSTOMER_ALIAS_TOO_LONG = String.format("Customer alias cannot exceed size of %d.", Customer.ALIAS_MAX);
    String ADDRESS_STREET1_BLANK = "Street address cannot be blank.";
    String ADDRESS_STREET1_TOO_LONG = String.format("Street address cannot exceed size of %d.", Address.STREET1_MAX);
    String ADDRESS_STREET2_TOO_LONG = String.format("Street address 2 cannot exceed size of %d.", Address.STREET2_MAX);
    String ADDRESS_CITY_BLANK = "City cannot be blank.";
    String ADDRESS_CITY_TOO_LONG = String.format("City cannot exceed size of %d.", Address.CITY_MAX);
    String ADDRESS_STATE_TOO_LONG = String.format("State/Province/Municipality cannot exceed size of %d.", Address.STATE_MAX);
    String ADDRESS_COUNTRY_BLANK = "Country cannot be blank.";
    String ADDRESS_COUNTRY_TOO_LONG = String.format("Country cannot exceed size of %d.", Address.COUNTRY_MAX);
    String ADDRESS_POSTAL_CODE_TOO_LONG = String.format("Postal code cannot exceed size of %d.", Address.POSTAL_CODE_MAX);
    String HEADQUARTERS_INVALID = "Cannot parse headquarters flag.";
    String PARENT_CUSTOMER_ALIAS_TOO_LONG = String.format("Parent customer alias cannot exceed size of %d.", Customer.ALIAS_MAX);
}
