package com.inttra.mercury.rates.contract.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.Data;

import java.util.List;

@Data
public class ContractRatesConfig extends ApplicationConfiguration {
    private List<ServiceDefinition> mercuryServices;
}