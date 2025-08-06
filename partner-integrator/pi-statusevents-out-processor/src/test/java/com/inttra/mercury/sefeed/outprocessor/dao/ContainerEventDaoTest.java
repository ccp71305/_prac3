package com.inttra.mercury.sefeed.outprocessor.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContainerEventDaoTest {

    private DynamoDBMapper dynamoDBMapper;
    private DynamoDBMapperConfig dynamoDBMapperConfig;
    private ContainerEventDao dao;

    @BeforeEach
    void setUp() {
        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);
        dao = new ContainerEventDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    void testConstructor() {
        assertNotNull(dao);
    }

    @Test
    void testLoad() {
        String id = "test-id";
        ContainerEvent event = new ContainerEvent();
        when(dynamoDBMapper.load(ContainerEvent.class, id)).thenReturn(event);

        ContainerEvent result = dao.load(id);

        assertSame(event, result);
        verify(dynamoDBMapper, times(1)).load(ContainerEvent.class, id);
    }
}