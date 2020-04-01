package com.inttra.mercury.visibility.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

import java.util.List;

public class VisibilityApplicationConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;

    private List<DynamoDbTableCreationCommandConfig> dynamoDbTableCreationCommandConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

    public List<DynamoDbTableCreationCommandConfig> getDynamoDbTableCreationCommandConfig() {
        return dynamoDbTableCreationCommandConfig;
    }

    public DynamoDbTableCreationCommandConfig getTableConfig(String tableName) {
        List<DynamoDbTableCreationCommandConfig> dynamoDbTableCreationCommandConfigs = getDynamoDbTableCreationCommandConfig();
        return dynamoDbTableCreationCommandConfigs.stream()
                .filter((DynamoDbTableCreationCommandConfig dynamoDbTableCreationCommandConfig) -> tableName.equals(dynamoDbTableCreationCommandConfig.getTableName()))
                .findFirst()
                .orElse(null);
    }
}
