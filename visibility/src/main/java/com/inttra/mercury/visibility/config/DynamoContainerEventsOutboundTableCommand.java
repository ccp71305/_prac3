package com.inttra.mercury.visibility.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventOutbound;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoContainerEventsOutboundTableCommand extends AbstractDynamoCommand<VisibilityApplicationConfig> {

    public DynamoContainerEventsOutboundTableCommand() {
        super();
    }

    @Override
    public void run(Bootstrap<VisibilityApplicationConfig> bootstrap,
                    Namespace namespace,
                    VisibilityApplicationConfig applicationConfig) throws InterruptedException {

        DynamoDbTableCreationCommandConfig tableConfig = applicationConfig.getTableConfig(ContainerEventOutbound.TABLE_NAME);
        execute((client, dynamoDBMapper) -> {
            createTableAndWaitUntilActive(client, dynamoDBMapper, ContainerEventOutbound.class, tableConfig.getReadThroughput(), tableConfig.getWriteThroughput(), tableConfig.getGlobalSecondaryIndexes());
            if (tableConfig.getGlobalSecondaryIndexes() != null) {
                createGlobalSecondaryIndexesIfNotExist(tableConfig.getGlobalSecondaryIndexes(), client, dynamoDBMapper, ContainerEventOutbound.class);
            }
        }, applicationConfig.getDynamoDbConfig());
    }
}

