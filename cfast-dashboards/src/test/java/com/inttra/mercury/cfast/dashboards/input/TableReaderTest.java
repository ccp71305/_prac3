package com.inttra.mercury.cfast.dashboards.input;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConsumedCapacity;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.cfast.dashboards.framework.EventConsumer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class TableReaderTest {
    private static final String TABLE_NAME = "tableName";
    private static final long RCU = 5l;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private AmazonDynamoDB amazonDynamoDB;

    @Mock
    private EventConsumer<Map<String, AttributeValue>> eventConsumer;

    private TableReader tableReader;

    @Before
    public void setUp() {
        tableReader = spy(new TableReader(amazonDynamoDB, TABLE_NAME, eventConsumer));
        given(tableReader.createRateLimiter((int) RCU)).willReturn(mock(RateLimiter.class));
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
        verify(eventConsumer, times(24)).onAdd(any());
        verify(eventConsumer, never()).onRemove(any());
        verify(eventConsumer, never()).onUpdate(any(), any());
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
