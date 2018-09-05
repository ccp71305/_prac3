package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.core.StreamEventHandler;
import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;

public class ForecastEventHandler implements StreamEventHandler {
    private final Subscriber<LightForecast> subscriber;

    public ForecastEventHandler(Subscriber<LightForecast> subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void handleEvent(BaseStreamEvent event) {
        StreamEventType type = event.getType();
        switch (type) {
            case FORECAST_ADDED:
                subscriber.onAdd(((ForecastAddedEvent) event).getItem());
                break;
            case FORECAST_UPDATED:
                ForecastUpdatedEvent realEvent = (ForecastUpdatedEvent) event;
                subscriber.onUpdate(realEvent.getOldItem(), realEvent.getNewItem());
                break;
            case FORECAST_REMOVED:
                subscriber.onRemove(((ForecastRemovedEvent) event).getItem());
                break;
            default: break;
        }
    }
}
