package com.inttra.mercury.visibility.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

import java.util.List;

public class VisibilityApplicationConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;

    private List<DynamoDbTableConfig> dynamoDbTableConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

    public List<DynamoDbTableConfig> getDynamoDbTableConfig() {
        return dynamoDbTableConfig;
    }
}
