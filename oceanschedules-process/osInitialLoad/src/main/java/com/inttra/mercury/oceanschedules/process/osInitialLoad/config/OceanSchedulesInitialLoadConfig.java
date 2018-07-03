package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class OceanSchedulesInitialLoadConfig extends ApplicationConfiguration implements Serializable {
    @JsonProperty
    private SparkConfig sparkConfig;

    @JsonProperty
    private S3Config s3Config;
}
