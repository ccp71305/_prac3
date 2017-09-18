package com.inttra.mercury.cam.forecast.model;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class MultiForecast {
    @Valid
    @NotEmpty
    private List<WeeklyQuantity> forecasts;

    @Valid
    @NotNull
    private ForecastDetails details;

    public List<Forecast> toSingleWeekForecasts() {
        return forecasts.stream().map(this::createForecast)
                .collect(Collectors.toList());
    }

    private Forecast createForecast(WeeklyQuantity f) {
        Forecast forecast = new Forecast();
        forecast.setYearAndWeek(f.getYearAndWeek());
        forecast.setQuantity(f.getQuantity());
        forecast.setDetails(details);
        return forecast;
    }
}
