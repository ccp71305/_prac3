package com.inttra.mercury.bl.resources.dto.wavebl;

public enum TitleStatus {
    ISSUED_TO("Issued"),
    UNCLAIMED_CONSIGNMENT_TO_CONSIGNEE_SHIPPER("Received Possession"),
    AMENDMENT_REQUESTED_BY_CONTACT("Amendment Requested"),
    AMENDMENT_REQUESTED_BY_SHIPPER("Amendment Requested"),
    ACCEPTED_AMENDMENT_REQUEST("Amendment Accepted"),
    NONE("Sent Possession"),
    RESTRICTED_CONSIGNEE("Received Possession"),
    SURRENDER_REQUESTED_BY_CONTACT("Surrender Requested"),
    ACCEPTED_SURRENDER_REQUEST("Surrender Accomplished");

    TitleStatus(String description) {
        this.description = description;
    }

    private String description;

    public String getDescription() {
        return this.description;
    }
}
