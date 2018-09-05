package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OceanSchedulesLoaderConfig {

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
}
