package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;

@Slf4j
public class MultiForecastMapper implements ExcelRowMapper<MultiForecast> {

    private final ForecastDetailsMapper detailsMapper;
    private final QuantitiesMapper quantitiesMapper;

    @Inject
    public MultiForecastMapper(ForecastDetailsMapper detailsMapper,
                               QuantitiesMapper quantitiesMapper) {
        this.detailsMapper = detailsMapper;
        this.quantitiesMapper = quantitiesMapper;
    }

    @Override
    public Result<MultiForecast> map(ExcelRow row, ExcelRow headers, TenantContext tenantContext) {

        Result<ForecastDetails> forecastDetailsResult = detailsMapper.map(row, headers, tenantContext);
        Result<List<WeeklyQuantity>> quantitiesResult = quantitiesMapper.map(row, headers, tenantContext);

        List<Result<?>> mappingResults = asList(forecastDetailsResult, quantitiesResult);

        boolean failuresPresent = mappingResults.stream().anyMatch(Result::isFailure);

        if (failuresPresent) {
            return Result.failure(mappingResults.stream()
                    .flatMap(result -> result.getErrors().stream())
                    .collect(toList()));
        }

        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setDetails(forecastDetailsResult.get());
        multiForecast.setForecasts(quantitiesResult.get());

        return Result.success(multiForecast);
    }

}
