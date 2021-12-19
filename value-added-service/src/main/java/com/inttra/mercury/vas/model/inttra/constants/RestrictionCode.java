package com.inttra.mercury.vas.model.inttra.constants;

import io.swagger.annotations.ApiModel;

@ApiModel(description = "Standard Vessel Restriction Reasons")
public enum RestrictionCode {

    FULLY_BOOKED("Contract known/unknown, Vessel fully booked (booking stop)"),
    NO_ALLOCATION_AVAILABLE("Contract party known, no allocation available (fully utilized or exceeded)"),
    NOT_ALLOWED_TO_BOOK("Contract party known, but not allowed to book"),
    SPACE_AVAILABLE_RESTRICTIONS_FULFILLED("Contract party known, vessel capacity available, restrictions fulfilled"),
    SPACE_AVAILABLE_KNOWN_PARTY("Contract party known, vessel capacity available "),
    SPACE_AVAILABLE_UNKNOWN_PARTY("Contract party unknown, vessel capacity available"),
    UNCLEAR("Contract party unknown, vessel capacity available "),
    LIMITED_SPACE_AVAILABLE("Limited Space Available"),
    SPACE_NOT_AVAILABLE("Space Not Available"),
    CONTRACT_UNKNOWN("Contract Unknown");

    private final String value;

    RestrictionCode(String value) {
        this.value = value;
    }

}
