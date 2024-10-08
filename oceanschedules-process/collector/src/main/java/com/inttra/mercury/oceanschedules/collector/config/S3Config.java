package com.inttra.mercury.oceanschedules.collector.config;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Setter
@Getter
public class S3Config {

    @NotNull
    @Size(min = 1)
    private String s3WorkspaceBucket;

    @NotNull
    @Size(min = 1)
    private String s3SqsPayloadPath;

}
