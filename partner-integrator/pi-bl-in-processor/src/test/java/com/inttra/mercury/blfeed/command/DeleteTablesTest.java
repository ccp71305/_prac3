package com.inttra.mercury.blfeed.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTablesTest {

    @Mock
    private Bootstrap<BLApplicationConfig> mockBootstrap;

    @Mock
    private Namespace mockNamespace;

    @Mock
    private BLApplicationConfig mockConfig;

    @Mock
    private DynamoDbConfig mockDynamoDbConfig;

    @Mock
    private AmazonDynamoDB mockClient;

    @Mock
    private DynamoDBMapper mockMapper;

    @Mock
    private DynamoDBTableMapper<?, ?, ?> mockTableMapper;

    private DeleteTables deleteTables;

    @BeforeEach
    void setUp() {
        deleteTables = new DeleteTables();
    }

    @Test
    void constructor_ShouldSetCorrectNameAndDescription() {
        // Assert
        assertNotNull(deleteTables);
        assertEquals("delete-tables", deleteTables.getName());
        assertEquals("Delete all of the bl DynamoDB tables", deleteTables.getDescription());
    }

    @Test
    void run_ShouldDeleteAllTables_WhenTablesExist() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion-Table");
        
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);
        when(mockTableMapper.deleteTableIfExists()).thenReturn(true);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);

            // Act
            deleteTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig, times(2)).getDynamoDbConfig();
            verify(mockMapper).newTableMapper(BLVersion.class);
            verify(mockTableMapper).describeTable();
            verify(mockTableMapper).deleteTableIfExists();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
        }
    }

    @Test
    void run_ShouldHandleResourceNotFoundException_WhenTableNotFound() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        when(mockTableMapper.describeTable()).thenThrow(new ResourceNotFoundException("Table not found"));
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);

            // Act
            deleteTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert - Should not throw exception and should continue
            verify(mockConfig, times(2)).getDynamoDbConfig();
            verify(mockMapper).newTableMapper(BLVersion.class);
            verify(mockTableMapper).describeTable();
            verify(mockTableMapper, times(0)).deleteTableIfExists(); // Should not be called when exception occurs
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
        }
    }

    @Test
    void run_ShouldDeleteMultipleTables_WhenMultipleTablesExist() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        
        List<Class<?>> tables = Arrays.asList(BLVersion.class, BLVersion.class);
        
        TableDescription tableDescription1 = new TableDescription()
                .withTableName("BLVersion-Table-1");
        TableDescription tableDescription2 = new TableDescription()
                .withTableName("BLVersion-Table-2");
        
        DynamoDBTableMapper<?, ?, ?> mockTableMapper1 = mock(DynamoDBTableMapper.class);
        DynamoDBTableMapper<?, ?, ?> mockTableMapper2 = mock(DynamoDBTableMapper.class);
        
        when(mockTableMapper1.describeTable()).thenReturn(tableDescription1);
        when(mockTableMapper2.describeTable()).thenReturn(tableDescription2);
        when(mockTableMapper1.deleteTableIfExists()).thenReturn(true);
        when(mockTableMapper2.deleteTableIfExists()).thenReturn(true);
        
        when(mockMapper.newTableMapper(BLVersion.class))
                .thenReturn((DynamoDBTableMapper) mockTableMapper1)
                .thenReturn((DynamoDBTableMapper) mockTableMapper2);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);

            // Act
            deleteTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig, times(2)).getDynamoDbConfig();
            verify(mockMapper, times(2)).newTableMapper(BLVersion.class);
            verify(mockTableMapper1).describeTable();
            verify(mockTableMapper1).deleteTableIfExists();
            verify(mockTableMapper2).describeTable();
            verify(mockTableMapper2).deleteTableIfExists();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
        }
    }

    @Test
    void run_ShouldHandleMixedScenario_WhenSomeTablesExistAndSomeDoNot() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        
        List<Class<?>> tables = Arrays.asList(BLVersion.class, BLVersion.class, BLVersion.class);
        
        TableDescription tableDescription1 = new TableDescription()
                .withTableName("BLVersion-Table-1");
        TableDescription tableDescription3 = new TableDescription()
                .withTableName("BLVersion-Table-3");
        
        DynamoDBTableMapper<?, ?, ?> mockTableMapper1 = mock(DynamoDBTableMapper.class);
        DynamoDBTableMapper<?, ?, ?> mockTableMapper2 = mock(DynamoDBTableMapper.class);
        DynamoDBTableMapper<?, ?, ?> mockTableMapper3 = mock(DynamoDBTableMapper.class);
        
        when(mockTableMapper1.describeTable()).thenReturn(tableDescription1);
        when(mockTableMapper2.describeTable()).thenThrow(new ResourceNotFoundException("Table not found"));
        when(mockTableMapper3.describeTable()).thenReturn(tableDescription3);
        when(mockTableMapper1.deleteTableIfExists()).thenReturn(true);
        when(mockTableMapper3.deleteTableIfExists()).thenReturn(true);
        
        when(mockMapper.newTableMapper(BLVersion.class))
                .thenReturn((DynamoDBTableMapper) mockTableMapper1)
                .thenReturn((DynamoDBTableMapper) mockTableMapper2)
                .thenReturn((DynamoDBTableMapper) mockTableMapper3);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);

            // Act
            deleteTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig, times(2)).getDynamoDbConfig();
            verify(mockMapper, times(3)).newTableMapper(BLVersion.class);
            verify(mockTableMapper1).describeTable();
            verify(mockTableMapper1).deleteTableIfExists();
            verify(mockTableMapper2).describeTable();
            verify(mockTableMapper2, times(0)).deleteTableIfExists(); // Should not be called for missing table
            verify(mockTableMapper3).describeTable();
            verify(mockTableMapper3).deleteTableIfExists();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
        }
    }

    @Test
    void run_ShouldHandleEmptyTablesList() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        
        List<Class<?>> tables = Collections.emptyList();

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);

            // Act
            deleteTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig, times(2)).getDynamoDbConfig();
            verify(mockMapper, times(0)).newTableMapper(any());
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
        }
    }
}
