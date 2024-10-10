package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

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
}
