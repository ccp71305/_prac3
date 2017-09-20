package com.inttra.mercury.cam.forecast.service;


import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Optional;

@Singleton
public class ForecastService {
    private final ForecastDao forecastDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ForecastService(ForecastDao forecastDao, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.forecastDao = forecastDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public List<Forecast> find(int inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        return forecastDao.findForecasts(globalParticipantId, from, to);
    }

    public Optional<List<Forecast>> save(int inttraCompanyId, List<Forecast> forecasts) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        forecasts.forEach(f -> f.setGlobalParticipantId(globalParticipantId));
        return Optional.of(forecastDao.saveAll(forecasts));
    }
}
