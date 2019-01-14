package com.inttra.mercury.cam.forecast.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.collect.ImmutableList;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.exception.CannotEditForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.persistence.ForecastHeaderKeyFactory;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static java.util.Collections.singletonList;

@Slf4j
@Singleton
public class ForecastUpdater {
    private final ForecastDao forecastDao;
    private final AuditFactory auditFactory;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final ForecastEnricher forecastEnricher;
    private final Enricher<Forecast> forecastOutboundEnricher;
    private final ContractTrackerService contractTrackerService;
    private final ForecastValidator forecastValidator;
    private final ForecastHeaderSearchService forecastHeaderSearchService;
    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastHeaderKeyFactory forecastHeaderKeyFactory;

    @Inject
    public ForecastUpdater(final ForecastDao forecastDao,
                           final AuditFactory auditFactory,
                           final ForecastExternalDataReceiver forecastExternalDataReceiver,
                           final ForecastExternalDataValidator forecastExternalDataValidator,
                           final ForecastEnricher forecastEnricher,
                           final ForecastOutboundEnricher forecastOutboundEnricher,
                           final ContractTrackerService contractTrackerService,
                           final ForecastValidator forecastValidator,
                           ForecastHeaderSearchService forecastHeaderSearchService,
                           ForecastHeaderMapper forecastHeaderMapper, ForecastHeaderKeyFactory forecastHeaderKeyFactory) {
        this.forecastDao = forecastDao;
        this.auditFactory = auditFactory;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.forecastEnricher = forecastEnricher;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.forecastValidator = forecastValidator;
        this.forecastHeaderSearchService = forecastHeaderSearchService;
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastHeaderKeyFactory = forecastHeaderKeyFactory;
    }

    public Forecast update(TenantContext tenantContext, Forecast forecast) {
        validateWeekYear(singletonList(forecast));

        Optional<Forecast> existingForecastOptional = forecastDao
                .findOne(forecast.getUniqueId())
                .filter(tenantContext);
        Forecast existingForecast = existingForecastOptional.orElseThrow(CannotEditForecastException::new);

        ForecastDetails forecastDetails = forecast.getDetails();
        final ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(tenantContext, forecastDetails);
        forecastExternalDataValidator.validate(forecastDetails, externalData);
        forecastEnricher.enrichWithExternalData(forecast, externalData);
        forecast.setAudit(auditFactory.create(tenantContext, existingForecast));

        checkForecastIsUniqueByHeader(tenantContext, forecast);

        try {
            assignKeys(tenantContext, forecast);
            Forecast forecastSaved = forecastDao.save(forecast);
            contractTrackerService.updateForecastTrackers(forecast);
            forecastOutboundEnricher.enrich(forecastSaved);
            return forecastSaved;
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException("Forecast has been modified in the meantime.");
        }
    }

    private void assignKeys(TenantContext tenantContext, Forecast forecast) {
        ForecastHeader header = forecastHeaderMapper.toHeader(forecast);
        forecast.setHeaderHashKey(forecastHeaderKeyFactory.createHeaderHashKey(tenantContext, header));
    }

    private void checkForecastIsUniqueByHeader(TenantContext tenantContext, Forecast forecast) {
        YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());
        List<Forecast> forecastsByHeader = forecastHeaderSearchService.findForecasts(tenantContext,
                forecastHeaderMapper.toHeader(forecast),
                yearAndWeek, yearAndWeek);
        boolean matchingHeaderExists = forecastsByHeader.stream().map(Forecast::getUniqueId)
                .anyMatch(uniqueIdByHeader -> !uniqueIdByHeader.equals(forecast.getUniqueId()));
        if (matchingHeaderExists) {
            throw new ValidationException(ImmutableList.of("Forecast with the same header already exists"));
        }
    }


    private void validateWeekYear(List<Forecast> forecasts) {
        boolean invalidEntryPresent = forecasts.stream()
                .anyMatch(forecast -> !forecastValidator.isValidPeriod(forecast.getYearAndWeek()));

        if (invalidEntryPresent) {
            throw new ValidationException(singletonList(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED));
        }
    }
}
