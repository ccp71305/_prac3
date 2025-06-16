package com.inttra.mercury.webbl.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WebBLConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;

    @Valid
    @NotNull
    private AppianWayConfig appianWayConfig;

    @JsonProperty
    @NotNull
    private ESConfiguration blElasticSearchConfig;

    @JsonProperty
    @NotNull
    private EmailSenderConfig emailSenderConfig;

    @JsonProperty
    @NotNull
    private String snsEventTopicArn;

    @JsonProperty
    @NotNull
    private RetryConfig retryConfig;

    @JsonProperty
    @NotNull
    private String s3ArchiveBucket;
}
