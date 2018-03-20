package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class ForecastRemovedEvent implements BaseStreamEvent {
    private final LightForecast item;

    @Override
    public StreamEventType getType() {
        return StreamEventType.FORECAST_REMOVED;
    }
}
