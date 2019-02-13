package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.exception.CannotDeleteForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastSearcher;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static java.util.stream.Collectors.joining;

@Slf4j
@Singleton
public final class ForecastByHeaderDeleter {
    private static final String DELIMITER = "|";

    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastSearcher forecastSearcher;
    private final ForecastService forecastService;

    @Inject
    public ForecastByHeaderDeleter(
            ForecastHeaderMapper forecastHeaderMapper,
            ForecastSearcher forecastSearcher,
            ForecastService forecastService) {
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastSearcher = forecastSearcher;
        this.forecastService = forecastService;
    }

    public void deleteByHeader(TenantContext tenantContext, Forecast forecast) {
        ForecastHeader header = forecastHeaderMapper.toHeader(forecast);
        List<Forecast> existingForecasts = findHeaderMatchingForecasts(tenantContext, forecast, header);
        log.info("Found items to remove forecast by header: {}", existingForecasts.size());

        List<Result<Void>> deletionResults = existingForecasts.stream()
                .map(existingForecast -> deleteForecast(tenantContext, existingForecast))
                .collect(Collectors.toList());

        Result<List<Void>> result = Result.collectToList(deletionResults);
        if (result.isFailure()) {
            throw new CannotDeleteForecastException(
                    result.getErrors().stream().map(ErrorString::getErrorMessageKey).collect(joining(DELIMITER))
            );
        }
    }

    private Result<Void> deleteForecast(TenantContext tenantContext, Forecast forecast) {
        try {
            forecastService.delete(tenantContext, forecast.getUniqueId());
            log.info("Removed forecast via import: {}", forecast.getUniqueId());
            return Result.success();
        } catch (Exception ex) {
            return Result.failure(wrap("Cannot delete forecast with id " + forecast.getUniqueId() + ": " + ex.getMessage()));
        }
    }

    private List<Forecast> findHeaderMatchingForecasts(TenantContext tenantContext, Forecast forecast, ForecastHeader header) {
        return forecastSearcher.forecastsByHeaderAndWeekRange(
                tenantContext, header, forecast.getYearAndWeek(), forecast.getYearAndWeek());
    }
}
