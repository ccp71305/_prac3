package com.inttra.mercury.vas.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBValueAddedService;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class DynamoValueAddedServiceTableCommand extends AbstractDynamoCommand<ValueAddedServiceConfig> {
    private static final Map<String, Class> DYNAMODB_TABLE_CLASS = Map.of(DynamoDBValueAddedService.TABLE_NAME, DynamoDBValueAddedService.class);

    public DynamoValueAddedServiceTableCommand() {
        super();
    }

    @Override
    public void run(Bootstrap<ValueAddedServiceConfig> bootstrap,
                    Namespace namespace,
                    ValueAddedServiceConfig applicationConfig) throws InterruptedException {
        List<DynamoDbTableCreationCommandConfig> vasTableConfigs = applicationConfig.getDynamoDbTableConfig();
        if (vasTableConfigs == null || vasTableConfigs.isEmpty()) {
            log.info("No DynamoDB table configuration found for Value Added Service.");
            return;
        } 
        for (DynamoDbTableCreationCommandConfig tableConfig : vasTableConfigs) {
            Class<?> dynamoDbClass = DYNAMODB_TABLE_CLASS.get(tableConfig.getTableName());
            if (dynamoDbClass != null) {
                List<DynamoDbGsiConfig> globalSecondaryIndexes =
                        (tableConfig.getGlobalSecondaryIndexes() == null)
                                ? Collections.emptyList()
                                : tableConfig.getGlobalSecondaryIndexes();
                execute((client, dynamoDBMapper) -> {
                    createTableAndWaitUntilActive(client,
                            dynamoDBMapper,
                            dynamoDbClass,
                            tableConfig.getReadThroughput(),
                            tableConfig.getWriteThroughput(),
                            globalSecondaryIndexes);
                    if (!globalSecondaryIndexes.isEmpty()) {
                        createGlobalSecondaryIndexesIfNotExist(globalSecondaryIndexes,
                                client,
                                dynamoDBMapper,
                                dynamoDbClass);
                    }
                }, applicationConfig.getDynamoDbConfig());
            } else {
                log.warn("Table name {} does not have an associated class", tableConfig.getTableName());
            }
        } 
    }


}
