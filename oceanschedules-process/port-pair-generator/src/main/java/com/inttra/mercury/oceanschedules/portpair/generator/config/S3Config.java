package com.inttra.mercury.oceanschedules.portpair.generator.config;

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
