package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AwsConfig extends BaseAWSConfig {

    @NotNull
    @Size(min = 1)
    private String osLoaderQueueUrl;
}
