package com.inttra.mercury.visibility.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

import java.util.List;
import java.util.Set;

public class VisibilityApplicationConfig extends ApplicationConfiguration {

    private DynamoDbConfig dynamoDbConfig;
    private Set<SQSConfig> sqsConfigs;
    private ThreadPoolConfig threadPoolConfig;
    private EventLoggingConfig eventLoggingConfig;
    private ESConfiguration esConfiguration;
    private Features features;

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

    public Set<SQSConfig> getSqsConfigs() {return sqsConfigs;}

    public void setSqsConfigs(Set<SQSConfig> sqsConfigs) {
        this.sqsConfigs = sqsConfigs;
    }

    public ThreadPoolConfig getThreadPoolConfig() {
        return threadPoolConfig;
    }

    public void setThreadPoolConfig(ThreadPoolConfig threadPoolConfig) {
        this.threadPoolConfig = threadPoolConfig;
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

    public Features getFeatures() {
        return this.features;
    }
    public void setFeatures(Features features) {
        this.features = features;
    }
}
