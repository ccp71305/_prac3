package com.inttra.mercury.visibility.inbound.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DynamoContainerEventsOutboundTableCommandTest {

    @Mock
    Bootstrap<VisibilityInboundApplicationConfig> bootstrap;

    @Mock
    Namespace namespace;

    @Mock
    DynamoDbTableCreationCommandConfig commandConfig;

    @Mock
    VisibilityInboundApplicationConfig applicationConfig;

    @Mock
    DynamoDbConfig dynamoDbConfig;

    @Spy
    DynamoContainerEventsOutboundTableCommandWrapper command;

    @Test
    void testRun() throws InterruptedException {
        doReturn(commandConfig).when(applicationConfig).getTableConfig(eq(ContainerEventOutbound.CONTAINER_EVENTS_OUTBOUND_TABLE_NAME));
        doReturn(dynamoDbConfig).when(applicationConfig).getDynamoDbConfig();
        doReturn("int").when(dynamoDbConfig).getEnvironment();
        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());
        command.run(bootstrap, namespace, applicationConfig);
        verify(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());
        verify(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());

        doReturn(null).when(applicationConfig).getTableConfig(eq(ContainerEventOutbound.CONTAINER_EVENTS_OUTBOUND_TABLE_NAME));
        command.run(bootstrap, namespace, applicationConfig);
    }

    private static class DynamoContainerEventsOutboundTableCommandWrapper extends DynamoContainerEventsOutboundTableCommand {

        @Override
        protected void createTableAndWaitUntilActive(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz, Long readThroughput, Long writeThroughput, List<DynamoDbGsiConfig> gsiConfigs) throws InterruptedException {
        }

        @Override
        protected void createGlobalSecondaryIndexesIfNotExist(List<DynamoDbGsiConfig> dynamoDbGsiConfigs, AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz) {
        }
    }
}