package com.inttra.mercury.registration.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public class RegistrationConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @NotNull
    private EmailSenderConfig emailSenderConfig;
}
