package com.inttra.mercury.booking.config;

import javax.validation.constraints.NotNull;

import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class AppianWayConfig {

    @NotNull
    @NotEmpty
    private String s3WorkSpaceLocation;

    @NotNull
    @NotEmpty
    private String transformerSQSUrl;

    @NotNull
    @NotEmpty
    private String inQueueUrl;

    private int waitTimeSeconds;
    private int maxNumberOfMessages;
}
