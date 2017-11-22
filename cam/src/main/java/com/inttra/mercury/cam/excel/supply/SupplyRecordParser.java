package com.inttra.mercury.cam.excel.supply;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp;
import com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.TRADE_LANE_PATTERN;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastRegexUtil.toYearWeekString;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.apache.commons.lang3.StringUtils.trim;
import static org.apache.commons.lang3.StringUtils.trimToNull;

public class SupplyRecordParser {
    private static final DateTimeFormatter DATE_FORMATTER = new DateTimeFormatterBuilder().parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter();
    public static final int MAX_QTY = 9999;

    public static final String CARRIER_SCAC_INVALID = "Carrier %s is invalid.";
    public static final String INVALID_CONTRACT_FORMAT = "Invalid contract number format.";
    public static final String INVALID_CONTAINER_QUANTITY = "Container quantity must be a positive non-zero number.";
    public static final String INVALID_RATE_TYPE = "Rate type is invalid";
    public static final String INTERNAL_ERROR = "Internal error. Contact Service.";
    public static final String INVALID_TRADE_LANE = "Trade lane is invalid.";
    public static final String INVALID_CARRIER_SERVICE = "Invalid service for carrier '%s'.";

    public ProcessedRecord<SupplyExcelRow> parse(ExcelRow weekHeader, ExcelRow fieldHeader, ExcelRow valueRow) {
        final SupplyExcelRow row = new SupplyExcelRow();
        List<String> errors = new ArrayList<>();

        String scacWithDescription = valueRow.getColumnValue(SupplyExcelRow.Column.CARRIER_SCAC);
        row.setCarrierScac(getCarrierScac(scacWithDescription, errors));

        String contractNumberAndDates = valueRow.getColumnValue(SupplyExcelRow.Column.CONTRACT_ID);
        setContract(row, contractNumberAndDates, errors);


        String tradeLaneValue = trim(valueRow.getColumnValue(SupplyExcelRow.Column.TRADE_LANE));
        setTradeLane(row, tradeLaneValue, errors);

        setCarrierService(valueRow, row, errors);
        row.setPortOfLoadCode(trimToNull(valueRow.getColumnValue(SupplyExcelRow.Column.PORT_OF_LOAD_UNLOC)));

        final ArrayList<SupplyExcelRow.RateTypeWeekQty> weeklyQuantities = new ArrayList<>();
        for (int i = SupplyExcelRow.Column.WEEK_YEAR_QUANTITY; i < valueRow.getCells().size(); i++) {
            getTimetableItem(weekHeader, fieldHeader, valueRow, errors, i)
                    .ifPresent(weeklyQuantities::add);
        }
        if (weeklyQuantities.isEmpty()) {
            errors.add(ErrorMessages.NO_CONTAINERS_SCHEDULED);
        }
        row.setWeeklyQuantities(weeklyQuantities);
        return new ProcessedRecord<>(valueRow.getRowIndex(), row, errors);
    }

    private void setCarrierService(ExcelRow valueRow, SupplyExcelRow row, List<String> errors) {
        String carrierService = trim(valueRow.getColumnValue(SupplyExcelRow.Column.CARRIER_SERVICE_NAME));
        if (isBlank(carrierService)) {
            errors.add(String.format(INVALID_CARRIER_SERVICE, row.getCarrierScac()));
        } else {
            row.setCarrierServiceName(carrierService);
        }
    }

    private void setTradeLane(SupplyExcelRow row, String tradeLaneValue, List<String> errors) {
        if (TRADE_LANE_PATTERN.matcher(tradeLaneValue).matches()) {
            row.setTradeLane(tradeLaneValue);
        } else {
            errors.add(INVALID_TRADE_LANE);
        }
    }

    private Optional<SupplyExcelRow.RateTypeWeekQty> getTimetableItem(ExcelRow weekHeader, ExcelRow fieldHeader, ExcelRow valueRow, List<String> errors, int i) {
        final Integer qty = getQty(trim(valueRow.getColumnValue(i)), errors);
        if (qty > 0) {
            String rateTypeRaw = fieldHeader.getColumnValue(i);
            Optional<RateType> rateType = getRateType(rateTypeRaw, errors);
            if (rateType.isPresent()) {
                Optional<Integer> yearAndWeekOptional = getYearAndWeek(weekHeader, rateType.get(), i);
                if (yearAndWeekOptional.isPresent()) {
                    SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty = new SupplyExcelRow.RateTypeWeekQty(rateType.get(), yearAndWeekOptional.get(), qty);
                    return Optional.of(rateTypeWeekQty);
                } else {
                    errors.add(INTERNAL_ERROR);
                }
            }

        }
        return Optional.empty();
    }

    private Optional<RateType> getRateType(String rateTypeRaw, List<String> errors) {
        try {
            return Optional.of(RateType.valueOf(trim(rateTypeRaw)));
        } catch (Exception e) {
            errors.add(INVALID_RATE_TYPE);
        }
        return Optional.empty();
    }

    private void setContract(SupplyExcelRow row, String contractNumberAndDates, List<String> errors) {
        try {
            row.setContractNumber(ForecastRegexUtil.parseContractNumber(contractNumberAndDates));
            String contractFrom = ForecastRegexUtil.parseContractEffectiveFrom(contractNumberAndDates);
            LocalDate effectiveFrom = StringUtils.isNotEmpty(contractFrom) ? LocalDate.parse(contractFrom, DATE_FORMATTER) : null;

            String contractTo = ForecastRegexUtil.parseContractEffectiveTo(contractNumberAndDates);
            LocalDate effectiveTo = StringUtils.isNotEmpty(contractTo) ? LocalDate.parse(contractTo, DATE_FORMATTER) : null;

            row.setContractFrom(effectiveFrom);
            row.setContractTo(effectiveTo);
        } catch (Exception e) {
            errors.add(INVALID_CONTRACT_FORMAT);
        }
    }

    private Integer getQty(String qty, List<String> errors) {
        if (isNotBlank(qty)) {
            try {
                Integer quantity = Integer.valueOf(qty);
                if (quantity <= 0 || quantity > MAX_QTY) {
                    errors.add(INVALID_CONTAINER_QUANTITY);
                }
                return quantity;
            } catch (NumberFormatException e) {
                errors.add(INVALID_CONTAINER_QUANTITY);
            }
        }
        return 0;
    }

    private String getCarrierScac(String columnValue, List<String> errors) {
        String scacWithDescription = trim(columnValue);
        Matcher scacCodeMatcher = ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX.matcher(scacWithDescription);
        if (scacCodeMatcher.find()) {
            return trim(scacCodeMatcher.group(1));
        } else {
            errors.add(String.format(CARRIER_SCAC_INVALID, scacWithDescription));
        }
        return null;
    }

    private Optional<Integer> getYearAndWeek(ExcelRow weekHeader, RateType rateType, int i) {
        try {
            String yearAndWeek;
            if (RateType.FAK == rateType) {
                yearAndWeek = toYearWeekString(weekHeader.getColumnValue(i));
            } else if (RateType.NAC == rateType) {
                yearAndWeek = toYearWeekString(weekHeader.getColumnValue(i - 1));
            } else {
                return Optional.empty();
            }

            Integer yearAndWeekInt = Integer.valueOf(yearAndWeek);
            YearAndWeek.valueOf(yearAndWeekInt);
            return Optional.of(yearAndWeekInt);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
