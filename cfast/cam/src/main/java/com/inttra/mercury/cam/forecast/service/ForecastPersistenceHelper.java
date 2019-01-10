package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import java.util.Collections;

@Singleton
public class ForecastPersistenceHelper {

    private final AuditFactory auditService;
    private final ForecastEnricher forecastEnricher;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastDao forecastDao;
    private final ContractTrackerService contractTrackerService;
    private final IdFactory idFactory;

    @Inject
    public ForecastPersistenceHelper(AuditFactory auditService,
                                     ForecastEnricher forecastEnricher,
                                     ForecastExternalDataReceiver forecastExternalDataReceiver,
                                     ForecastDao forecastDao,
                                     ContractTrackerService contractTrackerService, IdFactory idFactory) {
        this.auditService = auditService;
        this.forecastEnricher = forecastEnricher;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastDao = forecastDao;
        this.contractTrackerService = contractTrackerService;
        this.idFactory = idFactory;
    }

    public void store(Forecast forecast, TenantContext tenantContext) {
        ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(
                tenantContext, forecast.getDetails());

        if (forecast.getUniqueId() == null) {
            forecast.setUniqueId(idFactory.get());
        }
        forecastEnricher.enrichWithExternalData(forecast, externalData);
        auditService.populate(tenantContext, forecast);
        forecastDao.save(tenantContext, forecast);
        contractTrackerService.saveAllForecastTrackers(Collections.singletonList(forecast));
    }
}
