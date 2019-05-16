package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.core.events.BaseStreamEvent;
import com.inttra.mercury.cfast.dashboards.core.events.StreamEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForecastUpdatedEvent implements BaseStreamEvent {
    private LightForecast oldItem;
    private LightForecast newItem;

    @Override
    public StreamEventType getType() {
        return StreamEventType.FORECAST_UPDATED;
    }
}
