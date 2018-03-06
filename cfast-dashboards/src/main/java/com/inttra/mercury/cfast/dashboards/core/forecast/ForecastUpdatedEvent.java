package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.Value;

@Value
public class ForecastUpdatedEvent implements BaseStreamEvent {
    private final LightForecast oldItem;
    private final LightForecast newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.FORECAST_UPDATED;
    }
}
