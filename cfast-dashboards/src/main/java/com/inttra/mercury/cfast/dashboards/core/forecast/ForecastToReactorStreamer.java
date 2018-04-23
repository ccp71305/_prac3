package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import com.inttra.mercury.cfast.ddbmodel.Forecast;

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
        LightForecast lightForecast = lightener.apply(item);
        reactor.pushEvent(new ForecastAddedEvent(lightForecast));
    }

    @Override
    public void onUpdate(Forecast oldItem, Forecast newItem) {
        LightForecast oldLightForecast = lightener.apply(oldItem);
        LightForecast newLightForecast = lightener.apply(newItem);
        reactor.pushEvent(new ForecastUpdatedEvent(oldLightForecast, newLightForecast));
    }

    @Override
    public void onRemove(Forecast removedItem) {
        LightForecast lightForecast = lightener.apply(removedItem);
        reactor.pushEvent(new ForecastRemovedEvent(lightForecast));
    }
}
