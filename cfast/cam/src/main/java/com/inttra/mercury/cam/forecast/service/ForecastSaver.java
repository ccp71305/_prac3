package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.exception.CannotEditForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.persistence.ForecastSearcher;
import com.inttra.mercury.cam.forecast.specifications.ValidQuantityUpdateSpecification;

import java.util.List;
import java.util.Optional;

@Singleton
public final class ForecastSaver {
    private static final String MULTIPLE_FORECASTS_FOUND
            = "Cannot save forecast as multiple forecasts with the same header and yearAndWeek have been found.";

    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastSearcher forecastSearcher;
    private final ForecastDao forecastDao;
    private final AuditFactory auditFactory;

    @Inject
    public ForecastSaver(
            ForecastHeaderMapper forecastHeaderMapper,
            ForecastSearcher forecastSearcher,
            ForecastDao forecastDao,
            AuditFactory auditFactory) {
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastSearcher = forecastSearcher;
        this.forecastDao = forecastDao;
        this.auditFactory = auditFactory;
    }

    public Forecast saveOrUpdateQuantity(TenantContext tenantContext, Forecast forecast) {
        ForecastHeader header = forecastHeaderMapper.toHeader(forecast);
        Optional<Forecast> existingForecastOrEmpty = findExistingForecast(tenantContext, forecast, header);

        Forecast forecastToSave = existingForecastOrEmpty
                .map(existingForecast -> updateQuantityOfExistingForecast(forecast, existingForecast))
                .orElse(forecast);

        auditFactory.populate(tenantContext, forecastToSave);
        return forecastDao.save(forecastToSave);
    }

    private Forecast updateQuantityOfExistingForecast(Forecast newForecast, Forecast existingForecast) {
        validateNewQuantity(newForecast, existingForecast);
        existingForecast.setQuantity(newForecast.getQuantity());
        existingForecast.setTeuQuantity(newForecast.getTeuQuantity());
        return existingForecast;
    }

    private Optional<Forecast> findExistingForecast(TenantContext tenantContext, Forecast forecast, ForecastHeader header) {
        List<Forecast> existingForecasts = forecastSearcher.forecastsByHeaderAndWeekRange(
                tenantContext, header, forecast.getYearAndWeek(), forecast.getYearAndWeek());
        if (existingForecasts.size() > 1) {
            throw new RuntimeException(String.join("\n",
                    MULTIPLE_FORECASTS_FOUND, header.toString(), Integer.toString(forecast.getYearAndWeek())));
        }
        return existingForecasts.stream().findFirst();
    }

    private void validateNewQuantity(Forecast newForecast, Forecast existingForecast) {
        if (new ValidQuantityUpdateSpecification().isInvalid(newForecast, existingForecast)) {
            throw new CannotEditForecastException(ValidQuantityUpdateSpecification.INVALID_QUANTITY_ERROR);
        }
    }
}
