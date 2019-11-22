package com.inttra.mercury.rates.contract.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class RatesConfig extends ApplicationConfiguration {
    private List<ServiceDefinition> mercuryServices;

    @NotNull
    private SpotRateConfig spotRateConfig;
}