package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class OceanSchedulesInitialLoadConfig implements Serializable {
    @JsonProperty
    private S3Config s3Config;

    @JsonProperty
    private SparkConfig sparkConfig;

    @JsonProperty
    private List<ServiceDefinition> serviceDefinitions;

}
