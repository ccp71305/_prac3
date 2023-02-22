package com.inttra.mercury.oceanschedules.process.loader.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class OceanSchedulesLoaderConfig {

    @Valid
    @NotNull
    private ElasticSearchConfig esConfig;

    @Valid
    @NotNull
    private S3Config s3Config;

    @Valid
    @NotNull
    private BaseAWSConfig awsConfig;

    @Valid
    @NotNull
    private SparkConfig sparkConfig;

    @NotNull
    private EventHandlerConfig eventHandlerConfig;

    private List<ServiceDefinition> serviceDefinitions;

}
