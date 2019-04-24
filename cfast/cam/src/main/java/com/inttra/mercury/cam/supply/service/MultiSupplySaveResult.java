package com.inttra.mercury.cam.supply.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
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
