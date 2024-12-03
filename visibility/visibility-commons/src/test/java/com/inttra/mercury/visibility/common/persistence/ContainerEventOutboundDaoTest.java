package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao.RESULT_SIZE_LIMIT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
public class ContainerEventOutboundDaoTest {

    @Spy
    ContainerEventOutboundDaoWrapper dao;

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

    private static class ContainerEventOutboundDaoWrapper extends ContainerEventOutboundDao {

        public static final int RESULT_SIZE_LIMIT = 5000;

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public ContainerEventOutboundDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public ContainerEventOutboundDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        protected List<ContainerEventOutbound> queryWithSizeLimit(String globalSecondaryIndexName, Map<String, AttributeValue> expressionAttributeValues, String queryExpression, String filterExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour, int rowLimit) {
            return Collections.emptyList();
        }
    }

    @Test
    public void getUnprocessedTransactions() {
        List<ContainerEventOutbound> results = new ArrayList<>();
        doReturn(results).when(dao).queryWithSizeLimit(
                eq(null),
                any(Map.class),
                eq("integrationProfileFormatId = :hashKeyValue AND sequenceNumber BETWEEN :srtKeyLower AND :srtKeyUpper"),
                eq(null),
                eq(DYNAMO_READ_BEHAVIOUR.CONSISTENT),
                eq(RESULT_SIZE_LIMIT));
        assertThat(dao.getUnprocessedTransactions(123, new Date())).isNotNull().isEmpty();

        Date timestamp1 = new Date();
        for (int i = 0; i < 5002; i++) {
            Date timestamp = new Date();
            if (i > 4995) {
                if (i == 4996) {
                    timestamp1 = new Date();
                }
                results.add(ContainerEventOutbound.builder().sequenceNumber(timestamp1.getTime() + "_" + i).build());
            }
            results.add(ContainerEventOutbound.builder().sequenceNumber(timestamp.getTime() + "_" + i).build());
        }
        assertThat(dao.getUnprocessedTransactions(123, new Date())).isNotNull().isNotEmpty();
    }
}