package com.inttra.mercury.booking.config;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
public class SpotRateConfig {

    @Valid
    @NotNull
    private boolean spotRatesEnabled = false;

    @Valid
    @NotNull
    private List<String> carrierCompanyIds;

    @Valid
    @NotNull
    private Map<Integer, Map<String, String>> carrierConfig;

}
