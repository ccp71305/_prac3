package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.exception.CannotEditForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.specifications.ValidQuantityUpdateSpecification;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ForecastUpdater {
    private final ForecastDao forecastDao;
    private final AuditFactory auditFactory;
    private final ForecastOutboundEnricher forecastOutboundEnricher;
    private final ContractTrackerService contractTrackerService;
    private final ForecastHeaderSearchService forecastHeaderSearchService;
    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastFactory forecastFactory;

    @Inject
    public ForecastUpdater(ForecastDao forecastDao,
                           AuditFactory auditFactory,
                           ForecastOutboundEnricher forecastOutboundEnricher,
                           ContractTrackerService contractTrackerService,
                           ForecastHeaderSearchService forecastHeaderSearchService,
                           ForecastHeaderMapper forecastHeaderMapper,
                           ForecastFactory forecastFactory) {
        this.forecastDao = forecastDao;
        this.auditFactory = auditFactory;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.forecastHeaderSearchService = forecastHeaderSearchService;
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastFactory = forecastFactory;
    }

    public Forecast update(TenantContext tenantContext, Forecast forecast) {
        Forecast forecastToSave = forecastFactory.createForecast(tenantContext, forecast);

        Optional<Forecast> existingForecastOptional = forecastDao
                .findOne(forecastToSave.getUniqueId())
                .filter(tenantContext);
        Forecast existingForecast = existingForecastOptional.orElseThrow(CannotEditForecastException::new);

        forecastToSave.setAudit(auditFactory.create(tenantContext, existingForecast));

        checkForecastIsUniqueByHeader(tenantContext, forecastToSave);
        validateNewQuantity(forecastToSave, existingForecast);

        Forecast forecastSaved = forecastDao.save(forecastToSave);
        contractTrackerService.updateForecastTrackers(forecastToSave);
        forecastOutboundEnricher.enrich(forecastSaved);
        return forecastSaved;
    }

    private void checkForecastIsUniqueByHeader(TenantContext tenantContext, Forecast forecast) {
        YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());
        List<Forecast> forecastsByHeader = forecastHeaderSearchService.findForecasts(tenantContext,
                forecastHeaderMapper.toHeader(forecast),
                yearAndWeek, yearAndWeek);
        boolean matchingHeaderExists = forecastsByHeader.stream().map(Forecast::getUniqueId)
                .anyMatch(uniqueIdByHeader -> !uniqueIdByHeader.equals(forecast.getUniqueId()));
        if (matchingHeaderExists) {
            throw new ValidationException(ImmutableList.of("Forecast with the same data already exists."));
        }
    }

    private void validateNewQuantity(Forecast newForecast, Forecast existingForecast) {
        if (new ValidQuantityUpdateSpecification().isInvalid(newForecast, existingForecast)) {
            throw new CannotEditForecastException(ValidQuantityUpdateSpecification.INVALID_QUANTITY_ERROR);
        }
    }
}
