package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public final class ForecastSaveService {
    private final ForecastSaver forecastSaver;
    private final ContractTrackerService contractTrackerService;
    private final ForecastOutboundEnricher forecastOutboundEnricher;
    private final ForecastFactory forecastFactory;

    @Inject
    public ForecastSaveService(
            ForecastSaver forecastSaver,
            ForecastOutboundEnricher forecastOutboundEnricher,
            ContractTrackerService contractTrackerService,
            ForecastFactory forecastFactory) {
        this.forecastSaver = forecastSaver;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.forecastFactory = forecastFactory;
    }

    public MultiForecastSaveResult saveOrUpdateQuantity(TenantContext tenantContext, MultiForecast multiForecast) {
        List<Forecast> forecasts = forecastFactory.createForecasts(tenantContext, multiForecast);
        List<ForecastSaveResult> forecastSaveResults = forecasts.stream()
                .map(forecast -> saveAndPostProcess(tenantContext, forecast))
                .map(savedForecast -> ForecastSaveResult.success(savedForecast.getYearAndWeek(), savedForecast))
                .collect(toList());
        return MultiForecastSaveResult.success(forecastSaveResults);
    }

    public Forecast saveOrUpdateQuantity(TenantContext tenantContext, Forecast forecast) {
        Forecast forecastToSave = forecastFactory.createForecast(tenantContext, forecast);
        return saveAndPostProcess(tenantContext, forecastToSave);
    }

    private Forecast saveAndPostProcess(TenantContext tenantContext, Forecast forecast) {
        Forecast savedForecast = forecastSaver.saveOrUpdateQuantity(tenantContext, forecast);
        contractTrackerService.updateForecastTrackers(savedForecast);
        forecastOutboundEnricher.enrich(savedForecast);
        return savedForecast;
    }
}
