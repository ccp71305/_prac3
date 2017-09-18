package com.inttra.mercury.cam.forecast.model;

import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class MultiForecast {
    private int globalParticipantId;
    private List<WeeklyQuantity> forecasts;
    private ForecastDetails details;

    public List<Forecast> toSingleWeekForecasts() {
        return forecasts.stream()
                .map(f -> {
                    Forecast forecast = new Forecast();
                    forecast.setYearAndWeek(f.getYearAndWeek());
                    forecast.setQuantity(f.getQuantity());
                    forecast.setDetails(details);
                    forecast.setGlobalParticipantId(globalParticipantId);
                    return forecast;
                }).collect(Collectors.toList());
    }
}
