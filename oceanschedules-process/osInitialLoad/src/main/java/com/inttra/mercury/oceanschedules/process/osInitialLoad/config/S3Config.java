package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class S3Config implements Serializable {
    @JsonProperty
    private String s3Bucket;

    @JsonProperty
    private String s3File;

    @JsonProperty
    private String s3OutputBucket;

    @JsonProperty
    private String s3OutputPath;

}
