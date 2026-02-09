package com.inttra.mercury.booking.bridge.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class BookingBridgeConfig extends ApplicationConfiguration {

    @NotNull
    @NotBlank
    private String inQueueUrl;

    @NotNull
    @NotBlank
    private String snsTopicARN;

    @JsonProperty
    @NotNull
    private MQConfig mqConfig;

    private int waitTimeSeconds;
    private int maxNumberOfMessages;
    private boolean listenerEnabled = true;

    @Max(5)
    private int maxRetries =3;

    private int maxDelay = 10000;

    private int baseDelay = 100;

    @JsonProperty("dynamoDbConfig")
    private BaseDynamoDbConfig dynamoDbConfig;

}
