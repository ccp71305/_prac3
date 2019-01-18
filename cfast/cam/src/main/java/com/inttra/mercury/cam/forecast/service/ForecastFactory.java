package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastHeaderKeyFactory;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;

import java.util.List;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;

@Singleton
public final class ForecastFactory {
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final IdFactory idFactory;
    private final ForecastHeaderKeyFactory forecastHeaderKeyFactory;
    private final ForecastHeaderMapper forecastHeaderMapper;
    private final ForecastEnricher forecastEnricher;
    private final ForecastValidator forecastValidator;

    @Inject
    public ForecastFactory(ForecastExternalDataReceiver forecastExternalDataReceiver,
                           ForecastExternalDataValidator forecastExternalDataValidator,
                           IdFactory idFactory,
                           ForecastHeaderKeyFactory forecastHeaderKeyFactory,
                           ForecastHeaderMapper forecastHeaderMapper,
                           ForecastEnricher forecastEnricher,
                           ForecastValidator forecastValidator) {
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.idFactory = idFactory;
        this.forecastHeaderKeyFactory = forecastHeaderKeyFactory;
        this.forecastHeaderMapper = forecastHeaderMapper;
        this.forecastEnricher = forecastEnricher;
        this.forecastValidator = forecastValidator;
    }

    public List<Forecast> createForecasts(TenantContext tenantContext, MultiForecast multiForecast) {
        ForecastExternalData externalData = externalData(tenantContext, multiForecast.getDetails());
        return multiForecast.toSingleWeekForecasts().stream()
                .peek(forecast -> validateAndEnrichForecast(tenantContext, forecast, externalData))
                .collect(toList());
    }

    public Forecast createForecast(TenantContext tenantContext, Forecast forecast) {
        ForecastExternalData externalData = externalData(tenantContext, forecast.getDetails());
        validateAndEnrichForecast(tenantContext, forecast, externalData);
        return forecast;
    }

    private ForecastExternalData externalData(TenantContext tenantContext, ForecastDetails forecastDetails) {
        ForecastExternalData externalData = forecastExternalDataReceiver
                .getForecastExternalData(tenantContext, forecastDetails);
        forecastExternalDataValidator.validate(forecastDetails, externalData);
        return externalData;
    }

    private void validateAndEnrichForecast(TenantContext tenantContext, Forecast forecast, ForecastExternalData externalData) {
        validateYearAndWeek(forecast);

        if (forecast.getUniqueId() == null) {
            forecast.setUniqueId(idFactory.get());
        }

        forecast.setHeaderHashKey(
                forecastHeaderKeyFactory.createHeaderHashKey(
                        tenantContext, forecastHeaderMapper.toHeader(forecast)));

        forecastEnricher.enrichWithExternalData(forecast, externalData);
    }

    private void validateYearAndWeek(Forecast forecast) {
        if (!forecastValidator.isValidPeriod(forecast.getYearAndWeek())) {
            throw new ValidationException(singletonList(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED));
        }
    }
}
