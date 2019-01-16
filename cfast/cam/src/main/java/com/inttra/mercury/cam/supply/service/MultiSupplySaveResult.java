package com.inttra.mercury.cam.supply.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public final class MultiSupplySaveResult {
    private boolean hasGlobalErrors;

    private List<SupplySaveResult> results;
    private List<String> globalErrors;

    public static MultiSupplySaveResult success(List<SupplySaveResult> results) {
        return MultiSupplySaveResult.builder()
                .hasGlobalErrors(false)
                .results(results)
                .build();
    }

    public static MultiSupplySaveResult failure(List<String> globalErrors) {
        return MultiSupplySaveResult.builder()
                .hasGlobalErrors(true)
                .globalErrors(globalErrors)
                .build();
    }
}
