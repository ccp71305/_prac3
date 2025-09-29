package com.inttra.mercury.booking.bridge.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dynamo.CreateTables;
import com.inttra.mercury.booking.bridge.dynamo.DynamoSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateTablesTest {

    @Mock
    Bootstrap<BookingBridgeConfig> bootstrap;

    @Mock
    Namespace namespace;

    @Mock
    BookingBridgeConfig applicationConfig;

    @InjectMocks
    CreateTables createTables;

    @Test
    void testRun() throws Exception {
        try {
            DynamoDbConfig config = mock(DynamoDbConfig.class);
            when(applicationConfig.getDynamoDbConfig()).thenReturn(config);
            DynamoDBMapper mapper = Mockito.mock(DynamoDBMapper.class);
            DynamoDBTableMapper tableMapper = Mockito.mock(DynamoDBTableMapper.class);
            when(mapper.newTableMapper(Mockito.any())).thenReturn(tableMapper);
            when(mapper.generateCreateTableRequest(Mockito.any())).thenReturn(new CreateTableRequest().withTableName("testTable"));
            TableDescription tableDescription = Mockito.mock(TableDescription.class);
            when(tableMapper.describeTable()).thenReturn(tableDescription);
            when(tableDescription.getTableName()).thenReturn("TestTable");

            try (MockedStatic<DynamoSupport> dynamoSupportMock = Mockito.mockStatic(DynamoSupport.class)) {
                dynamoSupportMock.when(()-> DynamoSupport.newClient(Mockito.any())).thenReturn(mock(AmazonDynamoDB.class));
                dynamoSupportMock.when(() -> DynamoSupport.newMapper(Mockito.any(), Mockito.any()))
                        .thenReturn(mapper);
                try (MockedStatic<TableUtils> tableUtilsMock = Mockito.mockStatic(TableUtils.class)) {
                    tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(Mockito.any(), Mockito.any())).thenReturn(true);
                    createTables = new CreateTables();
                    createTables.run(bootstrap, namespace, applicationConfig);
                }
            }
        } catch (Exception e) {
            fail();
        }
    }

    @Test
    void testRun_1() {
        try {
            DynamoDbConfig config = mock(DynamoDbConfig.class);
            when(applicationConfig.getDynamoDbConfig()).thenReturn(config);
            DynamoDBMapper mapper = Mockito.mock(DynamoDBMapper.class);
            DynamoDBTableMapper tableMapper = Mockito.mock(DynamoDBTableMapper.class);
            when(mapper.newTableMapper(Mockito.any())).thenReturn(tableMapper);
            TableDescription tableDescription = Mockito.mock(TableDescription.class);
            when(tableMapper.describeTable()).thenReturn(tableDescription);
            when(tableDescription.getTableName()).thenReturn("testTable");

            try (MockedStatic<DynamoSupport> dynamoSupportMock = Mockito.mockStatic(DynamoSupport.class)) {
                AmazonDynamoDB client = mock(AmazonDynamoDB.class);
                dynamoSupportMock.when(() -> DynamoSupport.newClient(Mockito.any())).thenReturn(client);
                dynamoSupportMock.when(() -> DynamoSupport.newMapper(Mockito.any(), Mockito.any()))
                        .thenReturn(mapper);
                CreateTableRequest createTableRequest = mock(CreateTableRequest.class);
                when(createTableRequest.getTableName()).thenReturn("testTable");
                when(mapper.generateCreateTableRequest(Mockito.any())).thenReturn(createTableRequest);
                when(createTableRequest.withProvisionedThroughput(any())).thenReturn(createTableRequest);
                when(createTableRequest.withSSESpecification(any())).thenReturn(createTableRequest);
                GlobalSecondaryIndex gsi = mock(GlobalSecondaryIndex.class);
                when(gsi.getIndexName()).thenReturn("newIndex");
                when(createTableRequest.getGlobalSecondaryIndexes()).thenReturn(List.of(gsi));
                DescribeTableResult result = mock(DescribeTableResult.class);
                when(client.describeTable("testTable")).thenReturn(result);
                when(result.getTable()).thenReturn(tableDescription);
                GlobalSecondaryIndexDescription gsiDescription = mock(GlobalSecondaryIndexDescription.class);
                when(gsiDescription.getIndexName()).thenReturn("existingIndex");
                when(tableDescription.getGlobalSecondaryIndexes()).thenReturn(List.of(gsiDescription));

                try (MockedStatic<TableUtils> tableUtilsMock = Mockito.mockStatic(TableUtils.class)) {
                    tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(Mockito.any(), Mockito.any())).thenReturn(false);
                    createTables = new CreateTables();
                    createTables.run(bootstrap, namespace, applicationConfig);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

}