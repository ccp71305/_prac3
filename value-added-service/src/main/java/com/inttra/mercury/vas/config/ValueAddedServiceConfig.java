package com.inttra.mercury.vas.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Data;

import java.util.List;

@Data
public class ValueAddedServiceConfig extends ApplicationConfiguration {
    List<ExternalServiceDefinition> externalVasServices;

    private DynamoDbConfig dynamoDbConfig;
    private List<DynamoDbTableCreationCommandConfig> dynamoDbTableConfig;

    private String valueAddedServiceEnabled;

    private String snsEventTopicArn;

    public Boolean isValueAddedServiceEnabled() {
        return Boolean.parseBoolean(valueAddedServiceEnabled);
    }
}
