package com.inttra.mercury.cam.forecast.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.forecast.model.Forecast;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ForecastSaveResult {
    private boolean isSuccess;
    private int yearAndWeek;

    private List<String> errors;
    private Forecast forecast;

    public static ForecastSaveResult success(int yearAndWeek, Forecast forecast) {
        return ForecastSaveResult.builder()
                .isSuccess(true)
                .yearAndWeek(yearAndWeek)
                .forecast(forecast)
                .build();
    }

    public static ForecastSaveResult failure(int yearAndWeek, List<String> errors) {
        return ForecastSaveResult.builder()
                .isSuccess(false)
                .yearAndWeek(yearAndWeek)
                .errors(errors)
                .build();
    }
}