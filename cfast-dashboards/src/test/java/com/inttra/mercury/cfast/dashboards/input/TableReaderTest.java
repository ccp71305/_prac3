package com.inttra.mercury.cfast.dashboards.input;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConsumedCapacity;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class TableReaderTest {
    private static final String TABLE_NAME = "tableName";
    private static final long RCU = 5L;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private AmazonDynamoDB amazonDynamoDB;

    @Mock
    private Subscriber<Map<String, AttributeValue>> subscriber;

    @Mock
    private RateLimiter rateLimiter;

    @Captor
    private ArgumentCaptor<Map<String, AttributeValue>> itemCapturer;

    private TableReader tableReader;

    @Before
    public void setUp() {
        tableReader = new TableReader(amazonDynamoDB, TABLE_NAME, subscriber, (double permitsPerSecond) -> rateLimiter);
    }

    @Test
    public void shouldScanFullTable() {
        //given
        given(amazonDynamoDB.describeTable(TABLE_NAME).getTable().getProvisionedThroughput().getReadCapacityUnits())
                .willReturn(RCU);
        given(amazonDynamoDB.scan(any()))
                .willReturn(createScanResult(10, 5, true))
                .willReturn(createScanResult(10, 5, true))
                .willReturn(createScanResult(4, 2, false));

        //when
        tableReader.run();

        //then
        verify(subscriber, times(24)).onAdd(itemCapturer.capture());
        verify(subscriber, never()).onRemove(any());
        verify(subscriber, never()).onUpdate(any(), any());
        final List<Map<String, AttributeValue>> items = itemCapturer.getAllValues();
        assertThat(items).hasSize(24);
    }

    private ScanResult createScanResult(int amountOfItems, double consumedCapacityUnits, boolean hasLastEvaluatedKey) {
        ScanResult scanResult = new ScanResult();

        scanResult.setCount(amountOfItems);
        scanResult.setItems(IntStream.range(0, amountOfItems).mapToObj(i -> new HashMap<String, AttributeValue>()).collect(toList()));

        ConsumedCapacity consumedCapacity = new ConsumedCapacity();
        consumedCapacity.setCapacityUnits(consumedCapacityUnits);
        scanResult.setConsumedCapacity(consumedCapacity);

        scanResult.setLastEvaluatedKey(hasLastEvaluatedKey ? new HashMap<>() : null);

        return scanResult;
    }
}
