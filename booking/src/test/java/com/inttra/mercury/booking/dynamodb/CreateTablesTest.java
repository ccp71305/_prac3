package com.inttra.mercury.booking.dynamodb;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTablesTest{} /*{

    @Mock
    Bootstrap<BookingConfig> bootstrap;

    @Mock
    Namespace namespace;

    @Mock
    BookingConfig applicationConfig;

    @InjectMocks
    CreateTables createTables;

    @Test
    void testCreateTableIfNotExists() throws Exception {
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapper mockMapper = mock(DynamoDBMapper.class);
        CreateTableRequest mockCreateTableReq = mock(CreateTableRequest.class);
        DynamoDbConfig mockDynamoDbConfig = mock(DynamoDbConfig.class);

        when(applicationConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getRegionEndpoint()).thenReturn("http://localhost:8000");

        try (MockedStatic<DynamoSupport> mockedDynamoSupport = mockStatic(DynamoSupport.class)) {
            mockedDynamoSupport.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            when(mockMapper.newTableMapper(any())).thenReturn(mock(DynamoDBTableMapper.class));
            when(mockMapper.generateCreateTableRequest(any())).thenReturn(mockCreateTableReq);
            try (MockedStatic<TableUtils> mockedTableUtils = mockStatic(TableUtils.class)) {
                mockedTableUtils.when(() -> TableUtils.createTableIfNotExists(mockClient, mockCreateTableReq))
                        .thenReturn(true);

                CreateTables spyCreateTables = Mockito.spy(createTables);

                spyCreateTables.run(bootstrap, namespace, applicationConfig);

                mockedTableUtils.verify(() -> TableUtils.createTableIfNotExists(mockClient, mockCreateTableReq), times(1));
            }
        }
    }
}*/