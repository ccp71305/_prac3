package com.inttra.mercury.dupcheck.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class DupCheckConfiguration {

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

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
