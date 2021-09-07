package com.inttra.mercury.visibility.common.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

public class VisibilityApplicationConfig extends ApplicationConfiguration  implements DatabaseAppConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;

    private DynamoDbConfig dynamoDbConfig;
    private EventLoggingConfig eventLoggingConfig;
    private ESConfiguration esConfiguration;

    private List<DynamoDbTableCreationCommandConfig> dynamoDbTableCreationCommandConfig;

    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }
    public void setDynamoDbConfig(DynamoDbConfig dynamoDbConfig) {
        this.dynamoDbConfig = dynamoDbConfig;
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

    public EventLoggingConfig getEventLoggingConfig() {
        return eventLoggingConfig;
    }

    public void setEventLoggingConfig(EventLoggingConfig eventLoggingConfig) {
        this.eventLoggingConfig = eventLoggingConfig;
    }

    public ESConfiguration getEsConfiguration() {
        return esConfiguration;
    }
    public void setEsConfiguration(ESConfiguration esConfiguration) {
        this.esConfiguration = esConfiguration;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }
}
