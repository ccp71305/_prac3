package com.inttra.mercury.cam.core.validation;

public interface ErrorMessages {

    String CONTRACT_IS_REQUIRED = "Contract is required.";
    String CONTRACT_NUMBER_IS_INVALID = "Contract '%s' is an invalid contract.";
    String CARRIER_INVALID = "Carrier is invalid.";
    String CARRIER_SCAC_IS_INVALID = "Carrier '%s' is invalid.";
    String NO_CONTAINERS_SCHEDULED = "At least one container quantity is required.";
    String TRADE_LANE_INVALID = "Trade lane is invalid.";
    String CARRIER_SERVICE_INVALID = "Invalid service for carrier.";
    String INTERNAL_ERROR = "Internal error. Contact Service.";
    String CONTAINER_QUANTITY_INVALID = "MQC must be zero or a positive whole number, and no larger than 4 digits.";
    String CUSTOMER_ALIAS_IS_REQUIRED = "cfast.error.forecast.import.customer.alias.required";
    String CUSTOMER_ALIAS_IS_INVALID = "Account Alias '%s' is invalid.";
    String CUSTOMER_ALIAS_IN_USE = "cfast.error.customer.import.alias.inuse";
    String POL_IS_REQUIRED = "Port of Load is required.";
    String POD_IS_REQUIRED = "Port of Discharge is required.";
    String CANT_FIND_POL_BY_UNLOCODE = "Cannot find Port of Load for given location: '%s'";
    String CANT_FIND_POD_BY_UNLOCODE = "Cannot find Port of Discharge for given location: '%s'";
    String SERVICE_DOESNT_BELONG_TO_CARRIER = "'%s' is not a service of carrier '%s'.";
    String INVALID_RATE_TYPE_PREFERENCE = "Invalid rate type '%s', only FAK or NAC are allowed";
    String CARRIER_UNCONFIGURED = "C-FAST is not configured to use carrier '%s'.";
    String CONTRACT_EXPIRED = "Contract '%s' has expired.";
    String QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED = "Quantities for the past period are not allowed.";
    String NAC_AFTER_FAK_NOT_ALLOWED = "Allocation preference with only FAK rate type invalidates subsequent preferences.";
    String CARRIER_AND_CONTRACT_REQUIRED_FOR_NAC = "When Rate Type is NAC, Carrier and Contract are required.";
    String SAME_POL_AND_POD = "Port of Load and Port of Discharge cannot be same";
    String POD_IS_NOT_SEAPORT = "Port of Discharge must be a water port.";
    String POL_IS_NOT_SEAPORT = "Port of Load must be a water port.";
    String INVALID_CONTAINER_TYPE = "Invalid container type: %s";
    String CONTRACT_ALREADY_EXISTS = "Contract already exists.";
    String DUPLICATE_CONTRACTS = "Duplicate contracts found on row(s) %s";
    String DUPLICATE_CUSTOMERS = "cfast.error.customer.import.alias.duplicate";
    String CONTROLLING_BRANCH_ALIAS_INVALID = "Controlling Branch Alias is invalid.";
    String PARENT_CUSTOMER_ALIAS_INVALID = "Global Parent Alias is invalid.";
    String INCORRECT_WORKSHEET = "Invalid template.";
    String BOTH_MQCS_PROVIDED = "Contract MQC and Term MQC values provided. A contract cannot be imported with both.";
    String CONTRACT_WITHOUT_CARRIER = "A contract can only be specified if a carrier is specified.";
    String SERVICE_WITHOUT_CARRIER = "A service can only be specified if a carrier is specified.";
    String INVALID_CARRIER_SERVICE = "Invalid service for carrier '%s'.";
    String INVALID_CARRIER_SERVICE_FOR_TRADELANE = "Invalid service for trade lane '%s'.";
    String INVALID_EMPTY_TRADELANE = "Invalid blank trade lane.";
    String PORT_NOT_IN_SERVICE = "Port '%s' is not in service '%s'.";
    String INVALID_PORT = "Invalid port.";
}
