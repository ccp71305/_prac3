package com.inttra.mercury.visibility.inbound.persistence.dynamodb;

import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Index;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.ItemCollection;
import com.amazonaws.services.dynamodbv2.document.QueryOutcome;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.service.ContainerEventTableQueryResults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContainerEventTableDaoTest {

    @Mock
    Table table;

    @Mock
    DynamoDB dynamoDB;

    @Mock
    Index index;

    @Mock
    QueryOutcome queryOutcome;

    @Mock
    ContainerTrackingEventDao containerTrackingEventDao;

    @Mock
    ContainerEventDao containerEventDao;

    ContainerEventTableDao containerEventTableDao;

    @BeforeEach
    public void init() {
        VisibilityInboundApplicationConfig config = new VisibilityInboundApplicationConfig();
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment("int");
        config.setDynamoDbConfig(dynamoDbConfig);
        doReturn(table).when(dynamoDB).getTable(eq("int_" + ContainerEvent.CONTAINER_EVENTS_TABLE_NAME));
        containerEventTableDao = new ContainerEventTableDao(dynamoDB, config, containerTrackingEventDao, containerEventDao);
    }

    @Test
    void findByInttraReference() {
        setupMockObjects();
        ContainerEventTableQueryResults results = containerEventTableDao.findByInttraReference("ce:123");
        assertThat(results).isNotNull()
                .extracting("containerEventList").isNotNull();
    }

    @Test
    void findByEquipmentId() {
        setupMockObjects();
        ContainerEventTableQueryResults results = containerEventTableDao.findByEquipmentId("equip123");
        assertThat(results).isNotNull()
                .extracting("containerEventList").isNotNull();
    }

    @Test
    void findByBookingNumber() {
        setupMockObjects();
        ContainerEventTableQueryResults results = containerEventTableDao.findByBookingNumber("ocbn123");
        assertThat(results).isNotNull()
                .extracting("containerEventList").isNotNull();
    }

    @Test
    void findByBillOfLadingNumber() {
        setupMockObjects();
        ContainerEventTableQueryResults results = containerEventTableDao.findByBillOfLadingNumber("bl123");
        assertThat(results).isNotNull()
                .extracting("containerEventList").isNotNull();
    }

    @Test
    void saveContainerEvent() {
        ContainerEvent containerEvent = new ContainerEvent();
        doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
        containerEventTableDao.saveContainerEvent(containerEvent);
        verify(containerEventDao).save(any(ContainerEvent.class));
    }

    private void setupMockObjects() {
        Item item = Mockito.mock(Item.class);
        Item item2 = Mockito.mock(Item.class);
        doReturn("ce:123").when(item).get("id");
        doReturn("456").when(item2).get("id");
        doReturn(index).when(table).getIndex(anyString());
        ItemCollection<QueryOutcome> items = Mockito.mock(ItemCollection.class);
        doReturn(items).when(index).query(any(QuerySpec.class));
        doAnswer(invocationOnMock -> {
            Consumer<Item> consumer = invocationOnMock.getArgument(0);
            consumer.accept(item);
            consumer.accept(item2);
            return null;
        }).when(items).forEach(any(Consumer.class));
        List<ContainerEvent> events = List.of(ContainerEvent.builder().hashKey("ce:123").build(),
                ContainerEvent.builder().hashKey("456").build());
        doReturn(events).when(containerEventDao).findAll(anyIterable());
    }
}