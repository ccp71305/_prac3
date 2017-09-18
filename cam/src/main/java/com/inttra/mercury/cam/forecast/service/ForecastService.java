package com.inttra.mercury.cam.forecast.service;


import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ForecastService {
    private final ForecastDao forecastDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ForecastService(ForecastDao forecastDao, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.forecastDao = forecastDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public List<Forecast> find(int inttraCompanyId, YearAndWeek yearAndWeek) throws NetworkParticipantNotFoundException {
        try {
            final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
            return forecastDao.findForecasts(globalParticipantId, yearAndWeek);
        } catch (Exception e) {
            log.error("Failed to retrieve forecasts", e);
            throw new WebApplicationException(e, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public Optional<List<Forecast>> save(int inttraCompanyId, List<Forecast> forecasts) throws NetworkParticipantNotFoundException {
        try {
            final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
            forecasts.forEach(f -> f.setGlobalParticipantId(globalParticipantId));
            return Optional.of(forecastDao.saveAll(forecasts));
        } catch (Exception e) {
            log.error("Failed to save forecasts", e);
            throw new WebApplicationException(e, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }
}
