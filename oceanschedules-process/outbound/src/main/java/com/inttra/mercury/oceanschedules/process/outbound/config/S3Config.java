package com.inttra.mercury.oceanschedules.process.outbound.config;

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
    private String s3InputPath;

    @JsonProperty
    private String s3OutputBucket;

    @JsonProperty
    private String s3OutputPath;

    @JsonProperty
    private String s3DeltaPath;

    @JsonProperty
    private String s3TransformerBucket;

    @JsonProperty
    private String s3LogPath;

    @JsonProperty
    private String s3BridgeBucket;


}
