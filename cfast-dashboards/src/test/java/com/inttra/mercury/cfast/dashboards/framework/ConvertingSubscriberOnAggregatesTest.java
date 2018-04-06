package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.carrier.aggregation.SupplyAggregateProcessor;
import com.inttra.mercury.cfast.dashboards.carrier.converter.SupplyToSupplyAggregateConverter;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ConvertingSubscriberOnAggregatesTest {
    private static final int TENANT_ID = 190;
    private static final String TRADE_LANE = "AF-AS";
    private static final int CARRIER_ID = 120;
    private StoreProcessor<String, LightSupply> storeProcessor;
    private HashMapStore<String, LightSupply> flatStore;
    private HashMapStore<SupplyAggrKey, SupplyAggregate> aggregateStore;

    @Before
    public void setUp() {
        flatStore = new HashMapStore<>();
        storeProcessor = new StoreProcessor<>(flatStore);

        aggregateStore = new HashMapStore<>();
        SupplyAggregateProcessor supplyAggregateProcessor = new SupplyAggregateProcessor();

        AggregateProcessor<SupplyAggrKey, SupplyAggregate> aggregateProcessor = new AggregateProcessor<>(aggregateStore, supplyAggregateProcessor);

        storeProcessor.subscribe(new ConvertingSubscriber<>(new SupplyToSupplyAggregateConverter(), aggregateProcessor));
    }

    @Test
    public void shouldAggregateOnAddition() {
        //given
        LightSupply supply1 = createSupply("abcd-xyz", "contractId", 30);
        LightSupply supply2 = createSupply("efgh-abc", "contractId", 70);

        //when
        storeProcessor.add(supply1);
        storeProcessor.add(supply2);

        //then
        assertThat(flatStore.getItem(supply1.getKey())).hasValue(supply1);
        assertThat(flatStore.getItem(supply2.getKey())).hasValue(supply2);
        SupplyAggrKey key = SupplyAggrKey.builder()
                .globalParticipantId(TENANT_ID)
                .contractId("contractId")
                .tradeLane(TRADE_LANE)
                .carrierId(CARRIER_ID)
                .build();
        SupplyAggregate supplyAggregate = SupplyAggregate.builder()
                .key(key)
                .totalQty(100)
                .totalBooked(100)
                .build();
        assertThat(aggregateStore.getItem(key))
                .hasValue(supplyAggregate);
    }

    @Test
    public void shouldAggregateOnUpdate() {
        //given
        LightSupply supply1 = createSupply("abcd-xyz", "contractId", 30);
        LightSupply supply2 = createSupply("efgh-abc", "contractId", 70);
        LightSupply supply21 = createSupply("efgh-abc", "contractId", 25);

        //when
        storeProcessor.add(supply1);
        storeProcessor.add(supply2);
        storeProcessor.update(supply21);

        //then
        assertThat(flatStore.getItem(supply1.getKey())).hasValue(supply1);
        assertThat(flatStore.getItem(supply2.getKey())).hasValue(supply21);
        SupplyAggrKey key = SupplyAggrKey.builder()
                .globalParticipantId(TENANT_ID)
                .contractId("contractId")
                .tradeLane(TRADE_LANE)
                .carrierId(CARRIER_ID)
                .build();
        SupplyAggregate supplyAggregate = SupplyAggregate.builder()
                .key(key)
                .totalQty(55)
                .totalBooked(55)
                .build();
        assertThat(aggregateStore.getItem(key))
                .hasValue(supplyAggregate);
    }

    @Test
    public void shouldAggregateOnRemove() {
        //given
        LightSupply supply1 = createSupply("abcd-xyz", "contractId", 30);
        LightSupply supply2 = createSupply("efgh-abc", "contractId", 70);
        LightSupply supply21 = createSupply("efgh-abc", "contractId", 25);

        //when
        storeProcessor.add(supply1);
        storeProcessor.add(supply2);
        storeProcessor.remove(supply21);

        //then
        assertThat(flatStore.getItem(supply1.getKey())).hasValue(supply1);
        assertThat(flatStore.getItem(supply2.getKey())).isNotPresent();
        SupplyAggrKey key = SupplyAggrKey.builder()
                .globalParticipantId(TENANT_ID)
                .contractId("contractId")
                .tradeLane(TRADE_LANE)
                .carrierId(CARRIER_ID)
                .build();
        SupplyAggregate supplyAggregate = SupplyAggregate.builder()
                .key(key)
                .totalQty(30)
                .totalBooked(30)
                .build();
        assertThat(aggregateStore.getItem(key))
                .hasValue(supplyAggregate);
    }

    @Test
    public void shouldRemoveEmptyAggregateOnRemove() {
        //given
        LightSupply supply1 = createSupply("abcd-xyz", "contractId", 30);
        LightSupply supply2 = createSupply("efgh-abc", "contractId", 70);
        LightSupply supply21 = createSupply("efgh-abc", "contractId", 25);

        //when
        storeProcessor.add(supply1);
        storeProcessor.add(supply2);
        storeProcessor.remove(supply21);
        storeProcessor.remove(supply1);

        //then
        assertThat(flatStore.getItem(supply1.getKey())).isNotPresent();
        assertThat(flatStore.getItem(supply2.getKey())).isNotPresent();
        SupplyAggrKey key = SupplyAggrKey.builder()
                .globalParticipantId(TENANT_ID)
                .contractId("contractId")
                .tradeLane(TRADE_LANE)
                .carrierId(CARRIER_ID)
                .build();
        assertThat(aggregateStore.getItem(key)).isNotPresent();
    }

    private LightSupply createSupply(String uniqueId, String contractId, int qty) {
        return LightSupply.builder()
                .uniqueId(uniqueId)
                .globalParticipantId(TENANT_ID)
                .contractId(contractId)
                .carrierParticipantId(CARRIER_ID)
                .tradeLane(TRADE_LANE)
                .qty(qty)
                .supplyBookedQty(qty)
                .build();
    }
}
