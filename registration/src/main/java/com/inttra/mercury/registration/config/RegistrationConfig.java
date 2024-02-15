package com.inttra.mercury.registration.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @NotNull
    private EmailSenderConfig emailSenderConfig;

    @NotNull
    private EnvironmentConfig environmentConfig;
}
