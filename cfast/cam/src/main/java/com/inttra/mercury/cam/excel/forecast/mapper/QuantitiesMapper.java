package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NO_CONTAINERS_SCHEDULED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static com.inttra.mercury.cam.excel.ExcelDataParseUtil.parseYearAndWeek;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.WEEK_YEAR_HEADER_INVALID;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class QuantitiesMapper implements ExcelRowMapper<List<WeeklyQuantity>> {

    public static final int ZERO = 0;
    private final ForecastValidator weeklyQuantityValidator;

    @Inject
    public QuantitiesMapper(ForecastValidator weeklyQuantityValidator) {
        this.weeklyQuantityValidator = weeklyQuantityValidator;
    }

    @Override
    public Result<List<WeeklyQuantity>> map(ExcelRow row, ExcelRow headers, TenantContext tenantContext) {
        Set<ErrorString> errors = new HashSet<>();
        List<WeeklyQuantity> weeklyQuantities = new ArrayList<>();

        for (int i = ExcelColumn.WEEK_YEAR_QUANTITY; i < row.getCells().size(); i++) {
            String weekYearStr = headers.getColumnValue(i);
            String quantityStr = row.getColumnValue(i);

            Result<Integer> quantityResult = toIntegerQuantity(quantityStr);

            if (quantityResult.isFailure()) {
                errors.addAll(quantityResult.getErrors());
            }

            try {
                YearAndWeek yearAndWeek = parseYearAndWeek(weekYearStr);
                if (isNotBlank(quantityStr) && quantityResult.isPresent()) {
                    weeklyQuantities.add(new WeeklyQuantity(yearAndWeek.toInt(), quantityResult.get()));
                }
            } catch (RuntimeException e) {
                errors.add(ErrorString.wrap(WEEK_YEAR_HEADER_INVALID, weekYearStr));
            }
        }

        boolean outOfRangeQuantity = !weeklyQuantities.stream()
                .map(WeeklyQuantity::getQuantity)
                .allMatch(weeklyQuantity ->
                        weeklyQuantityValidator.isQuantityValid(weeklyQuantity) || Objects.equals(weeklyQuantity, ZERO));

        boolean invalidPeriods = !weeklyQuantities.stream()
                .map(WeeklyQuantity::getYearAndWeek)
                .allMatch(weeklyQuantityValidator::isValidPeriod);

        boolean noQuantitiesPresent = weeklyQuantities.isEmpty();

        if (outOfRangeQuantity) {
            errors.add(ErrorString.wrap(CONTAINER_QUANTITY_INVALID));
        }

        if (noQuantitiesPresent) {
            errors.add(ErrorString.wrap(NO_CONTAINERS_SCHEDULED));
        }

        if (invalidPeriods) {
            errors.add(ErrorString.wrap(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED));
        }

        if (errors.isEmpty()) {
            return Result.success(weeklyQuantities);
        } else {
            return Result.failure(errors);
        }
    }

    private Result<Integer> toIntegerQuantity(String quantityStr) {
        if (isBlank(quantityStr)) {
            return Result.success();
        }

        Integer quantity;
        try {
            quantity = Integer.valueOf(quantityStr);
        } catch (NumberFormatException e) {
            return Result.failure(ErrorString.wrap(CONTAINER_QUANTITY_INVALID));
        }
        return Result.success(quantity);
    }
}
