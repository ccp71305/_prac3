package com.inttra.mercury.cfast.dashboards.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.cfast.dashboards.carrier.aggregation.SupplyAggregateProcessor;
import com.inttra.mercury.cfast.dashboards.carrier.aggregation.SupplyProcessor;
import com.inttra.mercury.cfast.dashboards.carrier.converter.AllocationToSupplyConverter;
import com.inttra.mercury.cfast.dashboards.carrier.converter.SupplyToSupplyAggregateConverter;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.AuditRemovePredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.AuditUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.CompleteSupplyPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractsWithDatesPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.customer.converter.AllocationToForecastConverter;
import com.inttra.mercury.cfast.dashboards.framework.AggregateProcessor;
import com.inttra.mercury.cfast.dashboards.framework.CompoundSubscriber;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalStoreProcessor;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalSubscriber;
import com.inttra.mercury.cfast.dashboards.framework.ConvertingSubscriber;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;

import java.util.Arrays;

public class CarrierDashboardStoreModule extends AbstractModule {
    @Override
    protected void configure() {
        //stores
        bind(new TypeLiteral<Store<String, LightAllocation>>() {
        }).toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightSupply>>() {
        }).annotatedWith(Bindings.FlatSupplyStore.class)
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightSupply>>() {
        }).annotatedWith(Bindings.SemiAggrSupplyStore.class)
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<SupplyAggrKey, SupplyAggregate>>() {
        }).toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightContract>>() {
        }).toInstance(new HashMapStore<>());
    }

    @Provides
    @Singleton
    ContractEventHandler contractEventHandler(Store<String, LightContract> store) {
        ConditionalStoreProcessor<String, LightContract> contractStoreProcessor = new ConditionalStoreProcessor<>(store, new ContractsWithDatesPredicate(), new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
        return new ContractEventHandler(contractStoreProcessor);
    }

    @Provides
    @Singleton
    AllocationEventHandler allocationEventHandler(Store<String, LightAllocation> store,
                                                  AggregateProcessor<String, LightSupply> supplySummaryProcessor,
                                                  AggregateProcessor<String, LightForecast> forecastAggregateProcessor) {
        ConditionalStoreProcessor<String, LightAllocation> allocationStoreProcessor = new ConditionalStoreProcessor<>(store, new AuditUpdatePredicate(), new AuditRemovePredicate());
        AllocationEventHandler allocationEventHandler = new AllocationEventHandler(allocationStoreProcessor);
        ConvertingSubscriber<LightAllocation, LightSupply> supplySubscriber =
                new ConvertingSubscriber<>(new AllocationToSupplyConverter(), supplySummaryProcessor);
        ConvertingSubscriber<LightAllocation, LightForecast> forecastSubscriber =
                new ConvertingSubscriber<>(new AllocationToForecastConverter(), forecastAggregateProcessor);
        allocationStoreProcessor.subscribe(new CompoundSubscriber<>(Arrays.asList(supplySubscriber, forecastSubscriber)));
        return allocationEventHandler;
    }

    @Provides
    @Singleton
    SupplyEventHandler supplyEventHandler(@Bindings.FlatSupplyStore Store<String, LightSupply> store,
                                         AggregateProcessor<String, LightSupply> supplyAggregateProcessor) {
        ConditionalStoreProcessor<String, LightSupply> supplyStoreProcessor = new ConditionalStoreProcessor<>(store, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
        SupplyEventHandler supplyEventHandler = new SupplyEventHandler(supplyStoreProcessor);
        supplyStoreProcessor.subscribe(supplyAggregateProcessor);
        return supplyEventHandler;
    }

    @Provides
    @Singleton
    AggregateProcessor<String, LightSupply> getSupplySemiAggrProcessor(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> store,
                                                                       SupplyProcessor processor,
                                                                       AggregateProcessor<SupplyAggrKey, SupplyAggregate> supplyAggregateProcessor) {
        AggregateProcessor<String, LightSupply> supplySemiAggrProcessor = new AggregateProcessor<>(store, processor);
        ConvertingSubscriber<LightSupply, SupplyAggregate> supplyAggregateConvertingSubscriber = new ConvertingSubscriber<>(new SupplyToSupplyAggregateConverter(), supplyAggregateProcessor);
        ConditionalSubscriber<LightSupply> completeSupplyConditionalSubscriber = new ConditionalSubscriber<>(supplyAggregateConvertingSubscriber, new CompleteSupplyPredicate());
        supplySemiAggrProcessor.subscribe(completeSupplyConditionalSubscriber);
        return supplySemiAggrProcessor;
    }

    @Provides
    @Singleton
    AggregateProcessor<SupplyAggrKey, SupplyAggregate> getSupplyAggregateProcessor(Store<SupplyAggrKey, SupplyAggregate> store,
                                                                                   SupplyAggregateProcessor processor) {
        return new AggregateProcessor<>(store, processor);
    }
}
