package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class ContainerEventOutboundDaoTest {
    @Mock
    private DynamoDBCrudRepository dynamoDBCrudRepository;

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private ContainerEventOutboundDao containerEventOutboundDao;

    @BeforeEach
    public void setup() {
        containerEventOutboundDao = new ContainerEventOutboundDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    public void save() {
        String integrationProfileFormatId = "id";
        Subscription subscription = new Subscription();
        String inboundId = "in-id";
        ContainerEventOutbound containerEventOutbound = containerEventOutboundDao.save(
                integrationProfileFormatId,
                subscription,
                inboundId,
                null);
        assertEquals(integrationProfileFormatId, containerEventOutbound.getIntegrationProfileFormatId());
        assertNotNull(containerEventOutbound.getSequenceNumber());
    }
}