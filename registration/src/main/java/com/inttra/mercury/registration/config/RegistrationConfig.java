package com.inttra.mercury.registration.config;

import com.inttra.mercury.config.ApplicationConfiguration;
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
    private RegistrationDynamoConfig dynamoDbConfig;

    @NotNull
    private RegistrationEmailConfig emailSenderConfig;

    @NotNull
    private EnvironmentConfig environmentConfig;
}
