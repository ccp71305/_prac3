package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoContainerEventsOutboundTableCommand extends AbstractDynamoCommand<VisibilityInboundApplicationConfig> {

    public DynamoContainerEventsOutboundTableCommand() {
        super();
    }

    @Override
    public void run(Bootstrap<VisibilityInboundApplicationConfig> bootstrap,
                    Namespace namespace,
                    VisibilityInboundApplicationConfig applicationConfig) throws InterruptedException {

        DynamoDbTableCreationCommandConfig tableConfig = applicationConfig.getTableConfig(ContainerEventOutbound.CONTAINER_EVENTS_OUTBOUND_TABLE_NAME);
        if (tableConfig != null) {
            execute((client, dynamoDBMapper) -> {
                createTableAndWaitUntilActive(client, dynamoDBMapper, ContainerEventOutbound.class, tableConfig.getReadThroughput(), tableConfig.getWriteThroughput(), tableConfig.getGlobalSecondaryIndexes());
                if (tableConfig.getGlobalSecondaryIndexes() != null) {
                    createGlobalSecondaryIndexesIfNotExist(tableConfig.getGlobalSecondaryIndexes(), client, dynamoDBMapper, ContainerEventOutbound.class);
                }
            }, applicationConfig.getDynamoDbConfig());
        } else {
            log.error("MISSING CONFIG FOR {}", ContainerEventOutbound.CONTAINER_EVENTS_OUTBOUND_TABLE_NAME);
        }
    }
}

