package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoContainerEventsTableCommand extends AbstractDynamoCommand<VisibilityInboundApplicationConfig> {

    public DynamoContainerEventsTableCommand() {
        super();
    }

    @Override
    public void run(
            Bootstrap<VisibilityInboundApplicationConfig> bootstrap,
            Namespace namespace,
            VisibilityInboundApplicationConfig applicationConfig) throws InterruptedException {

        DynamoDbTableCreationCommandConfig containerEventsTableConfig = applicationConfig.getTableConfig(ContainerTrackingEvent.CONTAINER_EVENTS_TABLE_NAME);
        if (containerEventsTableConfig != null) {
            execute((client, dynamoDBMapper) -> {
                createTableAndWaitUntilActive(client, dynamoDBMapper, ContainerTrackingEvent.class, containerEventsTableConfig.getReadThroughput(), containerEventsTableConfig.getWriteThroughput(), containerEventsTableConfig.getGlobalSecondaryIndexes());
                createGlobalSecondaryIndexesIfNotExist(containerEventsTableConfig.getGlobalSecondaryIndexes(), client, dynamoDBMapper, ContainerTrackingEvent.class);
            }, applicationConfig.getDynamoDbConfig());
        } else {
            log.error("MISSING CONFIG FOR {}", ContainerTrackingEvent.CONTAINER_EVENTS_TABLE_NAME);
        }
    }


}
