package com.inttra.mercury.cfast.dashboards.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastEventHandler;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.customer.aggregation.ForecastAggregateProcessor;
import com.inttra.mercury.cfast.dashboards.customer.aggregation.ForecastProcessor;
import com.inttra.mercury.cfast.dashboards.customer.converter.ForecastToForecastAggregateConverter;
import com.inttra.mercury.cfast.dashboards.customer.predicate.CompleteForecastPredicate;
import com.inttra.mercury.cfast.dashboards.framework.AggregateProcessor;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalStoreProcessor;
import com.inttra.mercury.cfast.dashboards.framework.ConditionalSubscriber;
import com.inttra.mercury.cfast.dashboards.framework.ConvertingSubscriber;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;

public class CustomerDashboardStoreModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(new TypeLiteral<Store<String, LightForecast>>() {
        }).annotatedWith(Bindings.FlatForecastStore.class)
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<String, LightForecast>>() {
        }).annotatedWith(Bindings.SemiAggrForecastStore.class)
                .toInstance(new HashMapStore<>());

        bind(new TypeLiteral<Store<ForecastAggregateKey, ForecastAggregate>>() {
        }).toInstance(new HashMapStore<>());
    }

    @Provides
    @Singleton
    ForecastEventHandler forecastEventHandler(@Bindings.FlatForecastStore Store<String, LightForecast> store,
                                              AggregateProcessor<String, LightForecast> forecastSemiAggregateProcessor) {
        ConditionalStoreProcessor<String, LightForecast> forecastStoreProcessor =
                new ConditionalStoreProcessor<>(store, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());

        ForecastEventHandler forecastEventHandler = new ForecastEventHandler(forecastStoreProcessor);

        forecastStoreProcessor.subscribe(forecastSemiAggregateProcessor);

        return forecastEventHandler;
    }

    @Provides
    @Singleton
    AggregateProcessor<String, LightForecast> getForecastSemiAggregateProcessor(
            @Bindings.SemiAggrForecastStore Store<String, LightForecast> store,
            ForecastProcessor processor,
            AggregateProcessor<ForecastAggregateKey, ForecastAggregate> forecastAggregateProcessor) {
        AggregateProcessor<String, LightForecast> forecastSemiAggregateProcessor = new AggregateProcessor<>(store, processor);

        ConvertingSubscriber<LightForecast, ForecastAggregate> forecastConvertingSubscriber =
                new ConvertingSubscriber<>(new ForecastToForecastAggregateConverter(), forecastAggregateProcessor);

        ConditionalSubscriber<LightForecast> forecastCompleteSubscriber =
                new ConditionalSubscriber<>(forecastConvertingSubscriber, new CompleteForecastPredicate());

        forecastSemiAggregateProcessor.subscribe(forecastCompleteSubscriber);

        return forecastSemiAggregateProcessor;
    }

    @Provides
    @Singleton
    AggregateProcessor<ForecastAggregateKey, ForecastAggregate> getForecastAggregateProcessor(
            Store<ForecastAggregateKey, ForecastAggregate> store,
            ForecastAggregateProcessor processor) {
        return new AggregateProcessor<>(store, processor);
    }
}
