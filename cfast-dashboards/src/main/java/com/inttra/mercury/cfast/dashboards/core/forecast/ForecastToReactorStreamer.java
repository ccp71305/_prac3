package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.EventConsumer;
import com.inttra.mercury.cfast.ddbmodel.Forecast;

@Singleton
public class ForecastToReactorStreamer implements EventConsumer<Forecast> {
    private final Reactor reactor;
    private final ForecastToLightForecastConverter converter;

    @Inject
    public ForecastToReactorStreamer(Reactor reactor, ForecastToLightForecastConverter converter) {
        this.reactor = reactor;
        this.converter = converter;
    }

    @Override
    public void onAdd(Forecast item) {
        LightForecast lightForecast = converter.apply(item);
        reactor.pushEvent(new ForecastAddedEvent(lightForecast));
    }

    @Override
    public void onUpdate(Forecast oldItem, Forecast newItem) {
        LightForecast oldLightForecast = converter.apply(oldItem);
        LightForecast newLightForecast = converter.apply(newItem);
        reactor.pushEvent(new ForecastUpdatedEvent(oldLightForecast, newLightForecast));
    }

    @Override
    public void onRemove(Forecast removedItem) {
        LightForecast lightForecast = converter.apply(removedItem);
        reactor.pushEvent(new ForecastRemovedEvent(lightForecast));
    }
}
