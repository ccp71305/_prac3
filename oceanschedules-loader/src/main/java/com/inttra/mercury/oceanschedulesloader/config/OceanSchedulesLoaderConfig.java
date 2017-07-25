package com.inttra.mercury.oceanschedulesloader.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OceanSchedulesLoaderConfig {

    @JsonProperty
    private ElasticSearchConfig elasticSearchConfig;

    @JsonProperty
    private  S3Config s3Config;

}
