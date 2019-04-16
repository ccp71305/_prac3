package com.inttra.mercury.cam.forecast.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class MultiForecastSaveResult {
    private boolean hasGlobalErrors;

    private List<ForecastSaveResult> results;
    private List<String> globalErrors;

    public static MultiForecastSaveResult success(List<ForecastSaveResult> results) {
        return MultiForecastSaveResult.builder()
                .hasGlobalErrors(false)
                .results(results)
                .build();
    }

    public static MultiForecastSaveResult failure(List<String> globalErrors) {
        return MultiForecastSaveResult.builder()
                .hasGlobalErrors(true)
                .globalErrors(globalErrors)
                .build();
    }
}
