package com.inttra.mercury.shippinginstruction.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import com.inttra.mercury.shippinginstruction.model.dynamodb.DynamoDBSIDraft;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class DynamoSIDraftTableCommand extends AbstractDynamoCommand<SIApplicationConfig> {
    private static final Map<String, Class> DYNAMO_TABLE_CLASS = Map.of(DynamoDBSIDraft.TABLE_NAME, DynamoDBSIDraft.class);

    public DynamoSIDraftTableCommand() {
        super();
    }

    @Override
    public void run(Bootstrap<SIApplicationConfig> bootstrap,
                    Namespace namespace,
                    SIApplicationConfig applicationConfig) throws InterruptedException {
        List<DynamoDbTableCreationCommandConfig> siDraftTableConfigs = applicationConfig.getDynamoDbTableConfig();
        if (siDraftTableConfigs != null) {
            for(DynamoDbTableCreationCommandConfig tableConfig : siDraftTableConfigs) {
                Class<?> dynamoDbClass = DYNAMO_TABLE_CLASS.get(tableConfig.getTableName());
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
                        if (globalSecondaryIndexes.size() > 0) {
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


}
