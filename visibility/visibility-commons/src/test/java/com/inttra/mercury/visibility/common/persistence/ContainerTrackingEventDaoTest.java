package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerTrackingEventDaoTest {

    private static final List<ContainerTrackingEvent> events = populateEvents();
    @Spy
    ContainerTrackingEventDaoWrapper dao;

    @Test
    void testAllFindMethods() {
        doReturn(events).when(dao).query(anyString(), anyString(), eq(null), anyString());
        doReturn(events).when(dao).findAll(anyIterable());

        assertThat(dao.findByBkInttraReference("inttraRef")).isNotNull().isNotEmpty().isEqualTo(events);
        assertThat(dao.findByBillOfLading("blNum")).isNotNull().isNotEmpty().isEqualTo(events);
        assertThat(dao.findByEquipmentId("equipmentId")).isNotNull().isNotEmpty().isEqualTo(events);
        assertThat(dao.findByBookingNumber("bookingNumber")).isNotNull().isNotEmpty().isEqualTo(events);
        assertThat(dao.findBySiInttraReference("siRef")).isNotNull().isNotEmpty().isEqualTo(events);

        verify(dao, times(5)).query(anyString(), anyString(), eq(null), anyString());
        verify(dao, times(5)).findAll(anyIterable());
    }

    private static List<ContainerTrackingEvent> populateEvents() {
        List<ContainerTrackingEvent> events = new ArrayList<>();
        ContainerTrackingEvent event = new ContainerTrackingEvent();
        events.add(event);
        return events;
    }

    private class ContainerTrackingEventDaoWrapper extends ContainerTrackingEventDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public ContainerTrackingEventDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public ContainerTrackingEventDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        public List<ContainerTrackingEvent> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression) {
            return Collections.emptyList();
        }

        public List<ContainerTrackingEvent> findAll() {
            return findAll(null);
        }

        @Override
        public List<ContainerTrackingEvent> findAll(Iterable ids) {
            return Collections.emptyList();
        }
    }
}