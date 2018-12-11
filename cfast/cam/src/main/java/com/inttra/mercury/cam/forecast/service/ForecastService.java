package com.inttra.mercury.cam.forecast.service;


import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Preconditions;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.api.ForecastFinder;
import com.inttra.mercury.cam.forecast.exception.CannotEditForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;

import javax.annotation.Nonnull;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

@Singleton
public class ForecastService implements ForecastFinder {
    private final ForecastDao forecastDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final ForecastEnricher forecastEnricher;
    private final Enricher<Forecast> forecastOutboundEnricher;
    private final ContractTrackerService contractTrackerService;
    private final ForecastValidator forecastValidator;
    private final IdFactory idFactory;

    @Inject
    public ForecastService(final ForecastDao forecastDao,
                           final AuditService auditService,
                           final NetworkParticipantServiceClient networkParticipantServiceClient,
                           final ForecastExternalDataReceiver forecastExternalDataReceiver,
                           final ForecastExternalDataValidator forecastExternalDataValidator,
                           final ForecastEnricher forecastEnricher,
                           final ForecastOutboundEnricher forecastOutboundEnricher,
                           final ContractTrackerService contractTrackerService,
                           final ForecastValidator forecastValidator, IdFactory idFactory) {
        this.forecastDao = forecastDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.forecastEnricher = forecastEnricher;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
        this.forecastValidator = forecastValidator;
        this.idFactory = idFactory;
    }

    public List<Forecast> find(final int inttraCompanyId,
                               final YearAndWeek from,
                               final YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        List<Forecast> forecasts = forecastDao.findForecasts(globalParticipantId, from, to);
        forecastOutboundEnricher.enrich(forecasts);
        return forecasts;
    }

    public List<Forecast> findAllocated(final int globalParticipantId,
                                        final YearAndWeek from,
                                        final YearAndWeek to) {
        List<Forecast> forecasts = forecastDao.findAllocatedForecasts(globalParticipantId, from, to);
        forecastOutboundEnricher.enrich(forecasts);
        return forecasts;
    }

    @Override
    public Optional<Forecast> findOne(final TenantContext tenantContext, final String forecastId) {
        Optional<Forecast> forecast = forecastDao.findOne(forecastId)
                .filter(s -> s.getGlobalParticipantId() == tenantContext.getGlobalParticipantId());
        forecast.ifPresent(forecastOutboundEnricher::enrich);
        return forecast;
    }

    @Override
    public List<Forecast> findBatch(TenantContext tenantContext, List<String> forecastIds) {
        if (forecastIds == null || forecastIds.isEmpty()) {
            return emptyList();
        }
        List<Forecast> forecasts = forecastDao.findBatch(tenantContext, forecastIds);
        forecastOutboundEnricher.enrich(forecasts);
        return forecasts;
    }

    /**
     * Use @{TenantContext}
     */
    @Deprecated
    public Optional<Forecast> findOne(final int inttraCompanyId, final String forecastId) {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        Optional<Forecast> forecast = forecastDao.findOne(forecastId)
                .filter(s -> s.getGlobalParticipantId() == globalParticipantId);
        forecast.ifPresent(forecastOutboundEnricher::enrich);
        return forecast;
    }

    public List<Forecast> save(TenantContext tenantContext,
                               @Nonnull final List<Forecast> forecasts) throws NetworkParticipantNotFoundException, ValidationException {
        Preconditions.checkArgument(!forecasts.isEmpty(), "forecasts");
        validateWeekYear(forecasts);

        ForecastDetails forecastDetails = forecasts.get(0).getDetails();
        final ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(tenantContext, forecastDetails);
        forecastExternalDataValidator.validate(forecastDetails, externalData);
        forecastExternalDataValidator.validateOnExpiration(forecastDetails.getAllocationPreferences(), externalData.getContracts());

        forecasts.forEach(forecast -> {
            if (forecast.getUniqueId() == null) {
                forecast.setUniqueId(idFactory.get());
            }
            forecastEnricher.enrichWithExternalData(forecast, externalData);
            auditService.fillAuditInfo(forecast);
        });
        final List<Forecast> savedForecasts = forecastDao.saveAll(forecasts);

        // Execute after save to wait for forecastId generated
        savedForecasts.forEach(contractTrackerService::updateForecastTrackers);
        forecastOutboundEnricher.enrich(savedForecasts);
        return savedForecasts;
    }

    public Forecast update(TenantContext tenantContext, @Nonnull final Forecast forecast) throws NetworkParticipantNotFoundException, ValidationException {
        validateWeekYear(singletonList(forecast));

        Optional<Forecast> existingForecastOptional = forecastDao.findOne(forecast.getUniqueId());
        Forecast existingForecast = existingForecastOptional.orElseThrow(CannotEditForecastException::new);

        ForecastDetails forecastDetails = forecast.getDetails();
        final ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(tenantContext, forecastDetails);
        forecastExternalDataValidator.validate(forecastDetails, externalData);

        forecastEnricher.enrichWithExternalData(forecast, externalData);

        forecast.setAudit(auditService.generateAudit(existingForecast));
        try {
            Forecast forecastSaved = forecastDao.save(forecast);
            contractTrackerService.updateForecastTrackers(forecast);
            forecastOutboundEnricher.enrich(forecastSaved);
            return forecastSaved;
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException("Forecast has been modified in the meantime.");
        }
    }

    public void delete(final InttraPrincipal inttraPrincipal, final String uniqueId) {
        int inttraCompanyId = inttraPrincipal.getCompanyId();
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);

        Optional<Forecast> forecastOpt = forecastDao.findOne(uniqueId);

        Forecast forecast = forecastOpt.orElseThrow(NotFoundException::new);

        if (forecast.getGlobalParticipantId() != globalParticipantId) {
            throw new NotAuthorizedException("User is not authorized to delete these forecast.");
        }

        forecastDao.delete(forecast.getUniqueId());
        contractTrackerService.deleteByForecastId(forecast.getUniqueId());
    }

    private void validateWeekYear(List<Forecast> forecasts) {
        boolean invalidEntryPresent = forecasts.stream()
                .anyMatch(forecast -> !forecastValidator.isValidPeriod(forecast.getYearAndWeek()));

        if (invalidEntryPresent) {
            throw new ValidationException(singletonList(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED));
        }
    }
}
