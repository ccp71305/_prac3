package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import java.util.List;

@Singleton
public class ForecastPersistenceHelper {

    private final AuditService auditService;
    private final ForecastEnricher forecastEnricher;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastDao forecastDao;
    private final ContractTrackerService contractTrackerService;

    @Inject
    public ForecastPersistenceHelper(AuditService auditService,
                                     ForecastEnricher forecastEnricher,
                                     ForecastExternalDataReceiver forecastExternalDataReceiver,
                                     ForecastDao forecastDao,
                                     ContractTrackerService contractTrackerService) {
        this.auditService = auditService;
        this.forecastEnricher = forecastEnricher;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastDao = forecastDao;
        this.contractTrackerService = contractTrackerService;
    }

    public void store(MultiForecast multiForecast, User user) {
        ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(
                multiForecast.getDetails(),
                user.getCompanyId());

        List<Forecast> forecasts = multiForecast.toSingleWeekForecasts();
        enrichForecasts(forecasts, externalData, user);
        forecastDao.saveAll(forecasts);
        contractTrackerService.saveAllForecastTrackers(forecasts);
    }

    private void enrichForecasts(List<Forecast> forecasts, ForecastExternalData externalData, User user) {
        for (Forecast forecast : forecasts) {
            forecastEnricher.enrichWithExternalData(forecast, externalData);
            forecast.setAudit(auditService.generateAudit(forecast, user));
        }
    }
}
