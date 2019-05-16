package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForecastRemovedEvent implements BaseStreamEvent {
    private LightForecast item;

    @Override
    public StreamEventType getType() {
        return StreamEventType.FORECAST_REMOVED;
    }
}
