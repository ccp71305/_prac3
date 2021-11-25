package com.inttra.mercury.vas.model.inttra.constants;

import io.swagger.annotations.ApiModel;

@ApiModel(description = "This represents Schedule Details sent by a carrier")
public enum VesselSpaceAvailabilityStatus {
    AVAILABLE,
    NOT_AVAILABLE,
    MAYBE_AVAILABLE;
}
