package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum LocationDateType {
    EarliestDepartureDate,
    LatestDeliveryDate,
    BLReleaseDate,
    EstimatedArrivalDate,
    AMSFilingDueDate,
    EstimatedDepartureDate,
    ClosingDate;
}
