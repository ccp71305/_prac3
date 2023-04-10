package com.inttra.mercury.bl.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Data;

import java.util.List;

@Data
public class EblProviderDocumentConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;
    private List<DynamoDbTableConfig> dynamoDbTableConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

    public List<DynamoDbTableConfig> getDynamoDbTableConfig() {
        return dynamoDbTableConfig;
    }
}
