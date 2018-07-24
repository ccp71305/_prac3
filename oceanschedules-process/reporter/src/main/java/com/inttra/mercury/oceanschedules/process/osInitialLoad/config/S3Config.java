package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class S3Config implements Serializable {

    @JsonProperty
    private String inputS3Bucket;

    @JsonProperty
    private String inputS3BucketPrefix;

    @JsonProperty
    private String outputS3Bucket;

    @JsonProperty
    private String outputS3BucketPrefix;

    @JsonProperty
    private String reportFileName;

}
