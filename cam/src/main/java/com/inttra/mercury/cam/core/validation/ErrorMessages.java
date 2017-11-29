package com.inttra.mercury.cam.core.validation;

public interface ErrorMessages {

    String CONTRACT_INVALID = "Contract is invalid.";
    String CARRIER_INVALID = "Carrier is invalid.";
    String NO_CONTAINERS_SCHEDULED = "At least one container quantity is required.";
    String TRADE_LANE_INVALID = "Trade lane is invalid.";
    String CARRIER_SERVICE_INVALID = "Invalid service for carrier.";
    String INTERNAL_ERROR = "Internal error. Contact Service.";
    String CONTAINER_QUANTITY_INVALID = "Container quantity must be a positive non-zero number, and no larger than 4 digits.";
}
