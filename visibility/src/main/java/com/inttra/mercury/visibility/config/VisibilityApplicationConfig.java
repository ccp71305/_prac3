package com.inttra.mercury.visibility.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

public class VisibilityApplicationConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }
}
