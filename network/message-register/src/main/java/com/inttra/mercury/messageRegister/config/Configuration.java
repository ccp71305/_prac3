package com.inttra.mercury.messageRegister.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class Configuration {

    @Valid
    @NotNull
    private BaseDynamoDbConfig dynamoDbConfig;

    @JsonProperty
    @NotEmpty
    private String endpointUrl;

    @JsonProperty
    @NotEmpty
    private String region;

    @JsonProperty
    @NotEmpty
    private String service;

    @JsonProperty
    private String username;

    @JsonProperty
    private String password;

    @JsonProperty
    private int readTimeoutMillis = 3000;

    @JsonProperty
    private int connTimeoutMillis = 3000;
}
