package com.inttra.mercury.cam.supply.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public final class SupplySaveResult {
    private boolean isSuccess;
    private int yearAndWeek;

    private List<String> errors;
    private Supply supply;

    public static SupplySaveResult success(int yearAndWeek, Supply supply) {
        return SupplySaveResult.builder()
                .isSuccess(true)
                .yearAndWeek(yearAndWeek)
                .supply(supply)
                .build();
    }

    public static SupplySaveResult failure(int yearAndWeek, List<String> errors) {
        return SupplySaveResult.builder()
                .isSuccess(false)
                .yearAndWeek(yearAndWeek)
                .errors(errors)
                .build();
    }
}
