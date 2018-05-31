package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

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
}
