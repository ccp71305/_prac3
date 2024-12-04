package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventPending;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerEventPendingDaoTest {

    @Spy
    ContainerEventPendingDaoWrapper dao;

    @Test
    void getPendingTransactionsByDate() {
        ContainerEventPending pending = new ContainerEventPending();
        pending.setHashKey(LocalDate.now().toString());
        List<ContainerEventPending> pendingEvents = List.of(pending);
        doReturn(pendingEvents).when(dao).query(eq(null), anyString(), anyString(), anyString(), eq(DYNAMO_READ_BEHAVIOUR.CONSISTENT));
        assertThat(dao.getPendingTransactionsByDate(LocalDate.now(), "prefix")).isNotEmpty().isEqualTo(pendingEvents);
        verify(dao).query(eq(null), anyString(), anyString(), anyString(), eq(DYNAMO_READ_BEHAVIOUR.CONSISTENT));

        doThrow(new ProvisionedThroughputExceededException("Exception")).when(dao).query(eq(null), anyString(), anyString(), anyString(), eq(DYNAMO_READ_BEHAVIOUR.CONSISTENT));
        assertThrows(ProvisionedThroughputExceededException.class, () -> dao.getPendingTransactionsByDate(LocalDate.now(), "prefix"));
    }

    @Test
    void save() {
        ContainerEventPending pending = new ContainerEventPending();
        pending.setHashKey(LocalDate.now().toString());
        doReturn(pending).when(dao).save(any(ContainerEventPending.class));
        assertThat(dao.save("id1")).isEqualTo(pending);
        verify(dao).save(any(ContainerEventPending.class));
    }

    private static class ContainerEventPendingDaoWrapper extends ContainerEventPendingDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public ContainerEventPendingDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public ContainerEventPendingDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        public List<ContainerEventPending> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
            return Collections.emptyList();
        }
    }
}