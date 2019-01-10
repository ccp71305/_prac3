package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastHeaderKeyFactory;

import java.util.List;
import java.util.stream.Collectors;

@Singleton
public final class ForecastSaverService {
    private final ForecastSaver forecastSaver;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final IdFactory idFactory;
    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastHeaderKeyFactory forecastHeaderKeyFactory;
    private final ForecastEnricher forecastEnricher;
    private final Enricher<Forecast> forecastOutboundEnricher;
    private final ContractTrackerService contractTrackerService;

    @Inject
    public ForecastSaverService(
            ForecastSaver forecastSaver,
            ForecastExternalDataReceiver forecastExternalDataReceiver,
            ForecastExternalDataValidator forecastExternalDataValidator,
            IdFactory idFactory,
            ForecastHeaderMapper forecastHeaderMapper,
            ForecastHeaderKeyFactory forecastHeaderKeyFactory,
            ForecastEnricher forecastEnricher,
            Enricher<Forecast> forecastOutboundEnricher,
            ContractTrackerService contractTrackerService) {
        this.forecastSaver = forecastSaver;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.idFactory = idFactory;
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastHeaderKeyFactory = forecastHeaderKeyFactory;
        this.forecastEnricher = forecastEnricher;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
    }

    public List<Forecast> saveOrUpdateQuantity(TenantContext tenantContext, MultiForecast multiForecast) {
        ForecastDetails details = multiForecast.getDetails();

        ForecastExternalData externalData = forecastExternalDataReceiver
                .getForecastExternalData(tenantContext, details);
        forecastExternalDataValidator.validate(details, externalData);

        return multiForecast.toSingleWeekForecasts().stream()
                .map(forecast -> saveOrUpdateQuantity(tenantContext, forecast, externalData)) // TODO error handling
                .collect(Collectors.toList());
    }

    public Forecast saveOrUpdateQuantity(TenantContext tenantContext, Forecast forecast) {
        ForecastDetails details = forecast.getDetails();

        ForecastExternalData externalData = forecastExternalDataReceiver
                .getForecastExternalData(tenantContext, details);
        forecastExternalDataValidator.validate(details, externalData);

        return saveOrUpdateQuantity(tenantContext, forecast, externalData);
    }

    private Forecast saveOrUpdateQuantity(
            TenantContext tenantContext,
            Forecast forecast,
            ForecastExternalData externalData) {
        assignKeys(tenantContext, forecast);
        forecastEnricher.enrichWithExternalData(forecast, externalData);

        Forecast savedForecast = forecastSaver.saveOrUpdateQuantity(tenantContext, forecast);

        contractTrackerService.updateForecastTrackers(savedForecast);

        forecastOutboundEnricher.enrich(savedForecast);
        return savedForecast;
    }

    private void assignKeys(TenantContext tenantContext, Forecast forecast) {
        if (forecast.getUniqueId() == null) {
            forecast.setUniqueId(idFactory.get());
        }
        if (forecast.getHeaderHashKey() == null) {
            ForecastHeader header = forecastHeaderMapper.toHeader(forecast);
            forecast.setHeaderHashKey(
                    forecastHeaderKeyFactory.createHeaderHashKey(tenantContext, header));
        }
    }
}
