package com.inttra.mercury.reportbridge.booking.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingAdditionalDetails {
    private long versionId;
    private String comments;
    private String references;
    private String equipments;
    private String packages;
    private String packageTypes;
    private String containerTypes;
    private String trasportLegs;
    private String enrichedLocations;
}
