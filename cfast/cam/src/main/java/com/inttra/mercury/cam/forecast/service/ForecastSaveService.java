package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;

import java.util.List;

import static java.util.Collections.singletonList;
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
        try {
            List<Forecast> forecastsToSave = forecastFactory.createForecasts(tenantContext, multiForecast);
            return MultiForecastSaveResult.success(
                    forecastsToSave.stream()
                            .map(forecastToSave -> saveAndPostProcess(tenantContext, forecastToSave))
                            .collect(toList())
            );
        } catch (Exception ex) {
            return MultiForecastSaveResult.failure(singletonList(ex.getMessage()));
        }
    }

    public ForecastSaveResult saveOrUpdateQuantity(TenantContext tenantContext, Forecast forecast) {
        try {
            Forecast forecastToSave = forecastFactory.createForecast(tenantContext, forecast);
            return saveAndPostProcess(tenantContext, forecastToSave);
        } catch (Exception ex) {
            return ForecastSaveResult.failure(forecast.getYearAndWeek(), singletonList(ex.getMessage()));
        }
    }

    private ForecastSaveResult saveAndPostProcess(TenantContext tenantContext, Forecast forecast) {
        try {
            Forecast savedForecast = forecastSaver.saveOrUpdateQuantity(tenantContext, forecast);
            contractTrackerService.updateForecastTrackers(savedForecast);
            forecastOutboundEnricher.enrich(savedForecast);
            return ForecastSaveResult.success(forecast.getYearAndWeek(), savedForecast);
        } catch (Exception ex) {
            return ForecastSaveResult.failure(forecast.getYearAndWeek(), singletonList(ex.getMessage()));
        }
    }
}
