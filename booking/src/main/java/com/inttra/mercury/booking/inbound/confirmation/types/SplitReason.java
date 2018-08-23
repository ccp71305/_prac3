package com.inttra.mercury.booking.inbound.confirmation.types;

import lombok.Getter;


public enum SplitReason {
    Documentation("Documentation"),
    ContainersRolled("Roll"),
    PerContainerRelease("Container Release");

    SplitReason(String description) {
        this.description = description;
    }

    @Getter
    private String description;
}
