package com.inttra.mercury.cam.excel;

import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_SCAC_IS_INVALID;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.CONTRACT_NUMBER_INVALID;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.WEEK_YEAR_HEADER_INVALID;
import static com.inttra.mercury.cam.excel.ExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.ExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.ExcelRegexp.WEEK_YEAR_REGEX;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.trim;

public final class ExcelDataParseUtil {

    public static final DateTimeFormatter DATE_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter(Locale.ENGLISH);

    public static ContractNumber parseContract(String contract) {
        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (isBlank(contract) || !matcher.find()) {
            throw new RuntimeException(String.format(CONTRACT_NUMBER_INVALID, contract));
        }

        String number = trim(matcher.group(1));
        String effectiveFrom = trim(matcher.group(3));
        String effectiveUntil = trim(matcher.group(4));
        return new ContractNumber(number, toLocalDate(effectiveFrom), toLocalDate(effectiveUntil));
    }

    public static LocalDate toLocalDate(String dateStr) {
        return StringUtils.isNotEmpty(dateStr) ? LocalDate.parse(dateStr, DATE_FORMATTER) : null;
    }

    public static String parseCarrierScac(String carrierRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(carrierRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        } else {
            throw new RuntimeException(String.format(CARRIER_SCAC_IS_INVALID, carrierRawStr));
        }
    }

    public static String parseContainerTypeCode(String containerRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(containerRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        } else {
            throw new RuntimeException(String.format("Container type '%s' is invalid: ", containerRawStr));
        }
    }

    public static YearAndWeek parseYearAndWeek(String weekYearStr) {
        Matcher matcher = WEEK_YEAR_REGEX.matcher(weekYearStr);

        if (matcher.find()) {
            final String year = matcher.group(2);
            final String week = matcher.group(1);
            return new YearAndWeek(Integer.valueOf(year), Integer.valueOf(week));
        } else {
            throw new RuntimeException(String.format(WEEK_YEAR_HEADER_INVALID, weekYearStr));
        }
    }

    public static Optional<String> getCarrierScac(String columnValue, List<ErrorString> errors) {
        columnValue = StringUtils.defaultIfBlank(columnValue, StringUtils.EMPTY);

        String scacWithDescription = trim(columnValue);
        Matcher scacCodeMatcher = ExcelRegexp.CODE_WITH_DESCRIPTION_REGEX.matcher(scacWithDescription);
        if (!scacCodeMatcher.find()) {
            errors.add(wrap(ExcelErrorMessages.CARRIER_SCAC_INVALID, scacWithDescription));
            return Optional.empty();
        }

        return Optional.of(trim(scacCodeMatcher.group(1)));
    }

    public static Optional<RateType> getRateType(String rateTypeRaw) {
        try {
            return Optional.of(RateType.valueOf(trim(rateTypeRaw)));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public static Optional<Integer> getMqc(String mqcRaw, List<ErrorString> errors) {
        if (StringUtils.isBlank(mqcRaw)) {
            return Optional.empty();
        }
        try {
            Integer mqc = Integer.parseInt(mqcRaw);
            if (mqc < ContainerQuantity.MIN) {
                errors.add(wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
                return Optional.empty();
            }
            return Optional.of(mqc);
        } catch (Exception e) {
            errors.add(wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
            return Optional.empty();
        }
    }

    public static Optional<LocalDate> getLocalDate(Cell cell, String errorRequired, String errorFormat, List<ErrorString> errors) {
        if (cell == null || StringUtils.isBlank(cell.getV())) {
            errors.add(wrap(errorRequired));
            return Optional.empty();
        }
        try {
            if (cell.isNumber()) {
                return Optional.of(ExcelDateConverter.getLocalDate(Double.parseDouble(cell.getV())));
            }
            return Optional.ofNullable(ExcelDataParseUtil.toLocalDate(cell.getW()));
        } catch (Exception exception) {
            errors.add(wrap(errorFormat, cell.getW()));
            return Optional.empty();
        }
    }
}
