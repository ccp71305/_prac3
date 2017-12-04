package com.inttra.mercury.cam.core.validation;

public interface ErrorMessages {

    String CONTRACT_INVALID = "Contract is invalid.";
    String CARRIER_INVALID = "Carrier is invalid.";
    String CARRIER_SCAC_IS_INVALID = "Carrier '%s' is invalid.";
    String NO_CONTAINERS_SCHEDULED = "At least one container quantity is required.";
    String TRADE_LANE_INVALID = "Trade lane is invalid.";
    String CARRIER_SERVICE_INVALID = "Invalid service for carrier.";
    String INTERNAL_ERROR = "Internal error. Contact Service.";
    String CONTAINER_QUANTITY_INVALID = "Container quantity must be a positive non-zero number, and no larger than 4 digits.";
    String CUSTOMER_ALIAS_IS_REQUIRED = "Customer alias is required.";
    String CUSTOMER_ALIAS_IS_INVALID = "Customer alias '%s' is invalid.";
    String POL_IS_REQUIRED = "Port of Load is required.";
    String POD_IS_REQUIRED = "Port of Discharge is required.";
    String CANT_FIND_POL_BY_UNLOCODE = "Cannot find Port of Load for given location: '%s'";
    String CANT_FIND_POD_BY_UNLOCODE = "Cannot find Port of Discharge for given location: '%s'";
    String SERVICE_DOESNT_BELONG_TO_CARRIER = "'%s' is not a service of carrier '%s'.";
    String INVALID_RATE_TYPE_PREFERENCE = "Invalid rate type '%s', only FAK or NAC are allowed";
}
