package com.inttra.mercury.cam.forecast.api;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;

import java.util.List;
import java.util.Optional;

@ImplementedBy(ForecastService.class)
public interface ForecastFinder {
    Optional<Forecast> findOne(TenantContext tenantContext, String forecastId);

    List<Forecast> findBatch(TenantContext tenantContext, List<String> forecastIds);
}
