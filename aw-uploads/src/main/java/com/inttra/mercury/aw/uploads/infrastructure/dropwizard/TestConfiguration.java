package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
public final class TestConfiguration {
    @NotNull
    @Valid
    private AWSConfiguration s3AWSConfiguration;

    @NotNull
    @Valid
    private AWSConfiguration dynamoAWSConfiguration;
}
