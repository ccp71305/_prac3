package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class AggregateViewTest {
    @Mock
    private HashMapStore<SupplyAggrKey, SupplyAggregate> store;
    @Mock
    private EventConsumer<SupplyAggregate> eventConsumer;
    @Mock
    private Accumulator<SupplyAggregate> accumulator;
    @Mock
    private Reducer<SupplyAggregate> reducer;
    @InjectMocks
    private AggregateView<SupplyAggrKey, SupplyAggregate> aggregateView;

    @Before
    public void setUp() {
        aggregateView.streamEventsTo(eventConsumer);
    }

    @Test
    public void shouldHandleAddition() {
        //given
        SupplyAggregate supplyAggregate = createSupplyAggregate("contractId1", 100);

        //when
        aggregateView.add(supplyAggregate);

        //then
        verify(store).getItem(eq(supplyAggregate.getKey()));
        verify(store).putItem(eq(supplyAggregate));
        verify(eventConsumer).onAdd(eq(supplyAggregate));
    }

    @Test
    public void shouldHandleAdditionAsUpdate() {
        //given
        SupplyAggregate supplyAggregate = createSupplyAggregate("contractId1", 100);
        given(store.getItem(eq(supplyAggregate.getKey()))).willReturn(Optional.of(supplyAggregate));
        given(accumulator.accumulate(eq(supplyAggregate), eq(supplyAggregate))).willReturn(supplyAggregate);

        //when
        aggregateView.add(supplyAggregate);

        //then
        verify(store, times(2)).getItem(eq(supplyAggregate.getKey()));
        verify(store).putItem(eq(supplyAggregate));
        verify(eventConsumer).onUpdate(eq(supplyAggregate), eq(supplyAggregate));
    }

    @Test
    public void shouldHandleUpdates() {
        //given
        SupplyAggregate supplyAggregate = createSupplyAggregate("contractId1", 100);
        SupplyAggregate supplyAggregateUpdated = createSupplyAggregate("contractId1", 200);
        SupplyAggregate supplyAggregateAccumulated = createSupplyAggregate("contractId1", 300);
        given(store.getItem(eq(supplyAggregate.getKey()))).willReturn(Optional.of(supplyAggregate));
        given(accumulator.accumulate(eq(supplyAggregate), eq(supplyAggregateUpdated))).willReturn(supplyAggregateAccumulated);

        //when
        aggregateView.update(supplyAggregateUpdated);

        //then
        verify(store).getItem(eq(supplyAggregate.getKey()));
        verify(store).putItem(eq(supplyAggregateAccumulated));
        verify(eventConsumer).onUpdate(eq(supplyAggregate), eq(supplyAggregateAccumulated));
    }

    @Test
    public void shouldHandleRemovesAsUpdate() {
        //given
        SupplyAggregate supplyAggregate = createSupplyAggregate("contractId1", 100);
        SupplyAggregate supplyAggregateRemoved = createSupplyAggregate("contractId1", 1);
        SupplyAggregate supplyAggregateReduced = createSupplyAggregate("contractId1", 99);
        given(store.getItem(eq(supplyAggregate.getKey()))).willReturn(Optional.of(supplyAggregate));
        given(reducer.reduce(eq(supplyAggregate), eq(supplyAggregateRemoved))).willReturn(Optional.of(supplyAggregateReduced));

        //when
        aggregateView.remove(supplyAggregateRemoved);

        //then
        verify(store).getItem(eq(supplyAggregate.getKey()));
        verify(store).putItem(eq(supplyAggregateReduced));
        verify(eventConsumer).onUpdate(eq(supplyAggregate), eq(supplyAggregateReduced));
    }

    @Test
    public void shouldHandleRemoves() {
        //given
        SupplyAggregate supplyAggregate = createSupplyAggregate("contractId1", 100);
        SupplyAggregate supplyAggregateRemoved = createSupplyAggregate("contractId1", 1);
        given(store.getItem(eq(supplyAggregate.getKey()))).willReturn(Optional.of(supplyAggregate));
        given(reducer.reduce(eq(supplyAggregate), eq(supplyAggregateRemoved))).willReturn(Optional.empty());

        //when
        aggregateView.remove(supplyAggregateRemoved);

        //then
        verify(store).getItem(eq(supplyAggregate.getKey()));
        verify(store).removeItem(eq(supplyAggregate.getKey()));
        verify(eventConsumer).onRemove(eq(supplyAggregate));
    }


    private SupplyAggregate createSupplyAggregate(String contractId, int qty) {
        SupplyAggrKey key = SupplyAggrKey.builder()
                .carrierId(120)
                .tradeLane("AF-AF")
                .contractId(contractId)
                .globalParticipantId(190)
                .build();
        return SupplyAggregate.builder()
                .key(key)
                .totalQty(qty)
                .build();
    }

}
