package com.inttra.mercury.cam.excel.forecast;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.parseCarrierScac;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.parseContainerTypeCode;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.parseContractEffectiveFrom;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.parseContractEffectiveTo;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.parseContractNumber;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.toYearWeekString;

@Singleton
public class ForecastRecordParser {

    private static final String DEFAULT_STRING = "";

    public Result<ForecastExcelRow> parse(ExcelRow headers, ExcelRow valuesRow) {
        List<String> errors = new ArrayList<>();

        ForecastExcelRow record = new ForecastExcelRow();

        record.setCustomerName(valuesRow.getColumnValue(ForecastExcelRow.Column.CUSTOMER_NAME, DEFAULT_STRING));
        record.setCustomerAlias(valuesRow.getColumnValue(ForecastExcelRow.Column.CUSTOMER_ALIAS, DEFAULT_STRING));
        record.setPortOfLoad(valuesRow.getColumnValue(ForecastExcelRow.Column.PORT_OF_LOAD, DEFAULT_STRING));
        record.setPortOfDischarge(valuesRow.getColumnValue(ForecastExcelRow.Column.PORT_OF_DISCHARGE, DEFAULT_STRING));

        Result<List<ForecastExcelRow.AllocationPreference>> allocationPreferencesResult = parseAllocationPreferences(valuesRow);
        allocationPreferencesResult.ifPresent(record::setAllocationPreferences);
        errors.addAll(allocationPreferencesResult.getErrors());

        record.setComments(valuesRow.getColumnValue(ForecastExcelRow.Column.COMMENTS, DEFAULT_STRING));
        record.setContainerType(parseContainerTypeCode(valuesRow.getColumnValue(ForecastExcelRow.Column.CONTAINER_TYPE, DEFAULT_STRING)));

        Map<String, String> weekYearQuantity = new HashMap<>();
        for (int i = ForecastExcelRow.Column.WEEK_YEAR_QUANTITY; i < valuesRow.getCells().size(); i++) {
            Result<String> yearWeekResult = toYearWeekString(headers.getColumnValue(i));
            if (yearWeekResult.isPresent()) {
                String yearWeek = yearWeekResult.get();
                String quantity = valuesRow.getColumnValue(i);
                if (quantity != null) {
                    weekYearQuantity.put(yearWeek, quantity);
                }
            } else {
                errors.addAll(yearWeekResult.getErrors());
            }
        }

        record.setWeekYearQuantity(weekYearQuantity);

        if (errors.isEmpty()) {
            return Result.of(record);
        }
        return Result.errors(errors);
    }

    private Result<List<ForecastExcelRow.AllocationPreference>> parseAllocationPreferences(ExcelRow valuesRow) {
        List<String> errors = new ArrayList<>();
        Result<ForecastExcelRow.AllocationPreference> preference1Result = parseAllocationPreference(0, valuesRow);
        Result<ForecastExcelRow.AllocationPreference> preference2Result = parseAllocationPreference(1, valuesRow);
        Result<ForecastExcelRow.AllocationPreference> preference3Result = parseAllocationPreference(2, valuesRow);

        errors.addAll(Stream.of(preference1Result, preference2Result, preference3Result)
                .flatMap(result -> result.getErrors().stream()).collect(Collectors.toList()));

        List<ForecastExcelRow.AllocationPreference> preferences = new ArrayList<>();
        preference1Result.ifPresent(preferences::add);
        preference2Result.ifPresent(preferences::add);
        preference3Result.ifPresent(preferences::add);

        if (errors.isEmpty()) {
            return Result.of(preferences);
        }

        return Result.errors(errors);
    }

    private Result<ForecastExcelRow.AllocationPreference> parseAllocationPreference(int preferenceIndex, ExcelRow valuesRow) {
        int startColumnIndex = ForecastExcelRow.Column.AP_START_COLUMN + ForecastExcelRow.Column.AP_COLUMN_AMOUNT * preferenceIndex;
        String rateType = valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_RATE_TYPE, DEFAULT_STRING);
        String scac = parseCarrierScac(valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_CARRIER, DEFAULT_STRING));

        Result<String> contractNumberResult = parseContractNumber(valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_CONTRACT, DEFAULT_STRING));
        String effectiveFrom = parseContractEffectiveFrom(valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_CONTRACT, DEFAULT_STRING))
                .orElse(DEFAULT_STRING);
        String effectiveTo = parseContractEffectiveTo(valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_CONTRACT, DEFAULT_STRING))
                .orElse(DEFAULT_STRING);

        String carrierService = valuesRow.getColumnValue(startColumnIndex + ForecastExcelRow.Column.AP_PREFERRED_SERVICE, DEFAULT_STRING);

        ForecastExcelRow.AllocationPreference allocationPreference = new ForecastExcelRow.AllocationPreference(rateType,
                scac,
                contractNumberResult.orElse(DEFAULT_STRING),
                effectiveFrom,
                effectiveTo,
                carrierService);

        if (contractNumberResult.isPresent()) {
            return Result.of(allocationPreference);
        } else {
            return Result.errors(contractNumberResult.getErrors());
        }
    }
}
