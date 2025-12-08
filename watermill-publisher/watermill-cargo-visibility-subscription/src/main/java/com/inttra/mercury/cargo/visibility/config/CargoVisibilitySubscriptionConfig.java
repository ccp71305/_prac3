package com.inttra.mercury.cargo.visibility.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.watermill.commons.config.S3Config;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class CargoVisibilitySubscriptionConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @JsonProperty
    @NotNull
    private int listenerThreads;

    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsPickupConfig;

    @JsonProperty
    @NotNull
    @Valid
    private S3Config s3WorkspaceConfig;

    @JsonProperty
    @NotNull
    @Valid
    private String snsEventTopicArn;

    @JsonProperty
    @NotNull
    private WatermillServiceConfig watermillServiceConfig;

    @JsonProperty
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @JsonProperty
    @NotNull
    private List<DynamoDbTableCreationCommandConfig> dynamoDbTableCreationCommandConfig;

    public DynamoDbTableCreationCommandConfig getTableConfig(String tableName) {
        List<DynamoDbTableCreationCommandConfig> dynamoDbTableCreationCommandConfigs = getDynamoDbTableCreationCommandConfig();
        return dynamoDbTableCreationCommandConfigs.stream()
                .filter((DynamoDbTableCreationCommandConfig dynamoDbTableCreationCommandConfig) -> tableName.equals(dynamoDbTableCreationCommandConfig.getTableName()))
                .findFirst()
                .orElse(null);
    }
}

