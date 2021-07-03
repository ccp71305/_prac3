package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ContainerEventOutboundDaoTest {
    @Mocked
    private DynamoDBCrudRepository dynamoDBCrudRepository;

    @Mocked
    private DynamoDBMapper dynamoDBMapper;

    @Mocked
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private ContainerEventOutboundDao containerEventOutboundDao;

    @Before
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