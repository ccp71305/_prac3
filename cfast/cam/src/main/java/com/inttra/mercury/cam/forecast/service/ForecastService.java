package com.inttra.mercury.cam.forecast.service;


import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.api.ForecastFinder;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;

@Singleton
public class ForecastService implements ForecastFinder {
    private final ForecastDao forecastDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final Enricher<Forecast> forecastOutboundEnricher;
    private final ContractTrackerService contractTrackerService;

    @Inject
    public ForecastService(ForecastDao forecastDao,
                           NetworkParticipantServiceClient networkParticipantServiceClient,
                           ForecastOutboundEnricher forecastOutboundEnricher,
                           ContractTrackerService contractTrackerService) {
        this.forecastDao = forecastDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.forecastOutboundEnricher = forecastOutboundEnricher;
        this.contractTrackerService = contractTrackerService;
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
}
