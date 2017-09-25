package com.inttra.mercury.cam.forecast.service;


import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class ForecastService {
    private final ForecastDao forecastDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ForecastService(ForecastDao forecastDao, AuditService auditService, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.forecastDao = forecastDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public List<Forecast> find(int inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        return forecastDao.findForecasts(globalParticipantId, from, to);
    }

    public List<Forecast> save(User user, List<Forecast> forecasts) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        forecasts.forEach(forecast -> {
            forecast.setGlobalParticipantId(globalParticipantId);
            forecast.setAudit(auditService.generateAudit(forecast, user));
        });
        return forecastDao.saveAll(forecasts);
    }
}
