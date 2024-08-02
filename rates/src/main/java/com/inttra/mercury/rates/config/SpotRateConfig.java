package com.inttra.mercury.rates.config;

import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class SpotRateConfig {

    @Valid
    @NotNull
    private String spotRatesEnabled;

    @Valid
    @NotNull
    List<ExternalServiceDefinition> services;

    public boolean isSpotRatesEnabled(){
        return Boolean.parseBoolean(this.spotRatesEnabled);
    }

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;
}
