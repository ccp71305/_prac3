package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AwsConfig extends BaseAWSConfig {

    @NotNull
    @Size(min = 1)
    private String osLoaderQueueUrl;
}
