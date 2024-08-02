package com.inttra.mercury.rates.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class RatesConfig extends ApplicationConfiguration {
    @NotNull
    private SpotRateConfig spotRateConfig;
}