package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.persistence.ForecastSearcher;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ForecastHeaderSearchService {
    private final ForecastSearcher forecastSearcher;

    @Inject
    public ForecastHeaderSearchService(ForecastSearcher forecastSearcher) {
        this.forecastSearcher = forecastSearcher;
    }

    public List<Forecast> findForecasts(TenantContext tenantContext, ForecastHeader forecastHeader,
                                        YearAndWeek from, YearAndWeek to) {
        return forecastSearcher.forecastsByHeaderAndWeekRange(tenantContext, forecastHeader, from.toInt(), to.toInt());
    }
}
