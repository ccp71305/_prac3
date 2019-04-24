package com.inttra.mercury.cam.supply.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public final class SupplySaveResult {
    private boolean isSuccess;

    private int yearAndWeek;
    private RateType rateType;
    private Integer portLocationId;

    private List<String> errors;
    private Supply supply;

    public static SupplySaveResult success(int yearAndWeek, RateType rateType, Seaport seaport, Supply supply) {
        return SupplySaveResult.builder()
                .isSuccess(true)
                .yearAndWeek(yearAndWeek)
                .rateType(rateType)
                .portLocationId(seaport != null ? seaport.getLocationId() : null)
                .supply(supply)
                .build();
    }

    public static SupplySaveResult failure(int yearAndWeek, RateType rateType, Seaport seaport, List<String> errors) {
        return SupplySaveResult.builder()
                .isSuccess(false)
                .yearAndWeek(yearAndWeek)
                .rateType(rateType)
                .portLocationId(seaport != null ? seaport.getLocationId() : null)
                .errors(errors)
                .build();
    }
}
