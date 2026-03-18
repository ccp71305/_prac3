package com.inttra.mercury.booking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingControlTotals {

    private Integer totalContainerCount;
    private Integer totalPackageCount;
    private String totalWeight;
    private String totalWeightUnit;
    private String totalVolume;
    private String totalVolumeUnit;
}
