package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Setter
@Getter
public class AwsConfig {
    @Valid
    @NotNull
    private String inQueueUrl;

    @Valid
    @NotNull
    private int waitTimeSeconds;

    @Valid
    @NotNull
    private int maxNumberOfMessages;
}
