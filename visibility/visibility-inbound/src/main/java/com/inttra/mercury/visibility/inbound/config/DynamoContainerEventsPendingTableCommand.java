package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoContainerEventsPendingTableCommand extends AbstractDynamoCommand<VisibilityInboundApplicationConfig> {

    public DynamoContainerEventsPendingTableCommand() {
        super();
    }

    @Override
    public void run(Bootstrap<VisibilityInboundApplicationConfig> bootstrap,
                    Namespace namespace,
                    VisibilityInboundApplicationConfig applicationConfig) throws InterruptedException {

        DynamoDbTableCreationCommandConfig tableConfig = applicationConfig.getTableConfig(ContainerEventPending.CONTAINER_EVENTS_PENDING_TABLE_NAME);
        if (tableConfig != null) {
            execute((client, dynamoDBMapper) -> {
                createTableAndWaitUntilActive(client, dynamoDBMapper, ContainerEventPending.class, tableConfig.getReadThroughput(), tableConfig.getWriteThroughput(), tableConfig.getGlobalSecondaryIndexes());
                if (tableConfig.getGlobalSecondaryIndexes() != null) {
                    createGlobalSecondaryIndexesIfNotExist(tableConfig.getGlobalSecondaryIndexes(), client, dynamoDBMapper, ContainerEventPending.class);
                }
            }, applicationConfig.getDynamoDbConfig());
        } else {
            log.error("MISSING CONFIG FOR {}", ContainerEventPending.CONTAINER_EVENTS_PENDING_TABLE_NAME);
        }
    }
}

