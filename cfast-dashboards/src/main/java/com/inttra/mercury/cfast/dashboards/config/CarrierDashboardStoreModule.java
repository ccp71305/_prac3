package com.inttra.mercury.cfast.dashboards.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.cfast.dashboards.carrier.aggregation.SupplyAggregateProcessor;
import com.inttra.mercury.cfast.dashboards.carrier.aggregation.SupplyProcessor;
import com.inttra.mercury.cfast.dashboards.carrier.converter.AllocationToSupplyConverter;
import com.inttra.mercury.cfast.dashboards.carrier.converter.SupplyToSupplyAggregateConverter;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.CompleteSupplyPredicate;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.framework.AggregateView;
import com.inttra.mercury.cfast.dashboards.framework.FilteringPipe;
import com.inttra.mercury.cfast.dashboards.framework.Pipe;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;

import java.util.function.Function;

public class CarrierDashboardStoreModule extends AbstractModule {
    @Override
    protected void configure() {
        //stores
        bind(new TypeLiteral<Store<String, LightAllocation>>() {
        }).toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightSupply>>() {
        }).annotatedWith(Names.named("flatSupplyStore"))
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightSupply>>() {
        }).annotatedWith(Names.named("semiAggrSupplyStore"))
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<SupplyAggrKey, SupplyAggregate>>() {
        }).toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightContract>>() {
        }).toInstance(new HashMapStore<>());
    }

    @Provides
    @Singleton
    AllocationEventHandler allocationEventHandler(Store<String, LightAllocation> store,
                                                  AggregateView<String, LightSupply> supplySemiView) {
        AllocationEventHandler allocationFlatView = new AllocationEventHandler(store);
        allocationFlatView.streamEventsTo(new Pipe<>(new AllocationToSupplyConverter(), supplySemiView));
        return allocationFlatView;
    }

    @Provides
    @Singleton
    SupplyEventHandler supplyEventHandler(@Named("flatSupplyStore") Store<String, LightSupply> store,
                                         AggregateView<String, LightSupply> supplySemiView) {
        SupplyEventHandler supplyFlatView = new SupplyEventHandler(store);
        supplyFlatView.streamEventsTo(new Pipe<>(Function.identity(), supplySemiView));
        return supplyFlatView;
    }

    @Provides
    @Singleton
    AggregateView<String, LightSupply> getSupplySemiAggrView(@Named("semiAggrSupplyStore") Store<String, LightSupply> store,
                                                             SupplyProcessor processor,
                                                             AggregateView<SupplyAggrKey, SupplyAggregate> supplyAggregateView) {
        AggregateView<String, LightSupply> supplySemiAggrView = new AggregateView<>(store, processor);
        Pipe<LightSupply, SupplyAggregate> supplyAggregatePipe = new Pipe<>(new SupplyToSupplyAggregateConverter(), supplyAggregateView);
        FilteringPipe<LightSupply, SupplyAggregate> completeSupplyFilteringPipe = new FilteringPipe<>(supplyAggregatePipe, new CompleteSupplyPredicate());
        supplySemiAggrView.streamEventsTo(completeSupplyFilteringPipe);
        return supplySemiAggrView;
    }

    @Provides
    @Singleton
    AggregateView<SupplyAggrKey, SupplyAggregate> getSupplyAggregateView(Store<SupplyAggrKey, SupplyAggregate> store,
                                                                         SupplyAggregateProcessor processor) {
        return new AggregateView<>(store, processor);
    }
}
