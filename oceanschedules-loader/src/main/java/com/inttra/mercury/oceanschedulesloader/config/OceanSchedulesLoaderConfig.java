package com.inttra.mercury.oceanschedulesloader.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * Configuration class - YAML file will be mapped into this class
 */
@Data
public class OceanSchedulesLoaderConfig implements Serializable {

    @JsonProperty
    private ElasticSearchConfig elasticSearchConfig;

    @JsonProperty
    private S3Config s3Config;

}
