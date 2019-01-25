package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastSearcher;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public final class ForecastByHeaderDeleter {
    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastSearcher forecastSearcher;
    private final ForecastService forecastService;

    @Inject
    public ForecastByHeaderDeleter(
            ForecastHeaderMapper forecastHeaderMapper,
            ForecastSearcher forecastSearcher,
            ForecastService forecastService) {
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastSearcher = forecastSearcher;
        this.forecastService = forecastService;
    }

    public void deleteByHeader(TenantContext tenantContext, Forecast forecast) {
        ForecastHeader header = forecastHeaderMapper.toHeader(forecast);
        List<Forecast> existingForecasts = findHeaderMatchingForecasts(tenantContext, forecast, header);
        log.info("Found items to remove forecast by header: {}", existingForecasts.size());

        for (Forecast existingForecast : existingForecasts) {
            try {
                forecastService.delete(tenantContext, existingForecast.getUniqueId());
                log.info("Removed forecast via import: {}", existingForecast.getUniqueId());
            } catch (Exception ex) {
                log.error("Not allowed to delete supply.", ex);
            }
        }
    }

    private List<Forecast> findHeaderMatchingForecasts(TenantContext tenantContext, Forecast forecast, ForecastHeader header) {
        return forecastSearcher.forecastsByHeaderAndWeekRange(
                tenantContext, header, forecast.getYearAndWeek(), forecast.getYearAndWeek());
    }
}
