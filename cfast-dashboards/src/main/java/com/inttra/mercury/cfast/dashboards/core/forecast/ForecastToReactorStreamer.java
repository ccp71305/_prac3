package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import com.inttra.mercury.cfast.ddbmodel.Forecast;

import java.util.Optional;

@Singleton
public class ForecastToReactorStreamer implements Subscriber<Forecast> {
    private final Reactor reactor;
    private final ForecastLightener lightener;

    @Inject
    public ForecastToReactorStreamer(Reactor reactor, ForecastLightener lightener) {
        this.reactor = reactor;
        this.lightener = lightener;
    }

    @Override
    public void onAdd(Forecast item) {
        Optional<LightForecast> lightForecastOptional = lightener.apply(item);
        lightForecastOptional.ifPresent(lightForecast ->
                reactor.pushEvent(new ForecastAddedEvent(lightForecast)));
    }

    @Override
    public void onUpdate(Forecast oldItem, Forecast newItem) {
        Optional<LightForecast> oldLightForecast = lightener.apply(oldItem);
        Optional<LightForecast> newLightForecast = lightener.apply(newItem);
        if (oldLightForecast.isPresent() && newLightForecast.isPresent()) {
            reactor.pushEvent(new ForecastUpdatedEvent(oldLightForecast.get(), newLightForecast.get()));
        }
    }

    @Override
    public void onRemove(Forecast removedItem) {
        Optional<LightForecast> lightForecastOptional = lightener.apply(removedItem);
        lightForecastOptional.ifPresent(lightForecast ->
                reactor.pushEvent(new ForecastRemovedEvent(lightForecast)));
    }
}
