package com.inttra.mercury.booking.bridge.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@EqualsAndHashCode(callSuper = false)
public class BookingBridgeConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @NotNull
    @NotEmpty
    private String inQueueUrl;

    @NotNull
    @NotEmpty
    private String snsTopicARN;

    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;

    private int waitTimeSeconds;
    private int maxNumberOfMessages;
    private boolean listenerEnabled = true;

    @Max(5)
    private int maxRetries =3;

    private int maxDelay = 10000;

    private int baseDelay = 100;

}
