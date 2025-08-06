package com.inttra.mercury.oceanschedules.process.aggregator.config;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Setter
@Getter
public class OceanSchedulesAggregatorConfig {

    @Valid
    @NotNull
    private List<ServiceDefinition> serviceDefinitions;

    @Valid
    @NotNull
    private S3Config s3Config;

    @Valid
    @NotNull
    private AwsConfig awsConfig;

    @Valid
    @NotNull
    private SparkConfig sparkConfig;

    private EventHandlerConfig eventHandlerConfig;

    private ESConfiguration esConfiguration;

}
