package com.inttra.mercury.cam.excel.forecast.regex;

import com.inttra.mercury.cam.excel.Result;

import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.ExcelErrorMessages.CONTRACT_NUMBER_INVALID;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.WEEK_YEAR_HEADER_INVALID;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.WEEK_YEAR_REGEX;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.trim;

public class ForecastRegexUtil {

    public static String parseCarrierScac(String carrierRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(carrierRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return carrierRawStr;
    }

    public static String parseContainerTypeCode(String containerRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(containerRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return containerRawStr;
    }

    public static Result<String> toYearWeekString(String weekYearHeader) {
        if (isBlank(weekYearHeader)) {
            return Result.of(weekYearHeader);
        }

        Matcher matcher = WEEK_YEAR_REGEX.matcher(weekYearHeader);
        if (!matcher.find()) {
            return Result.errors(String.format(WEEK_YEAR_HEADER_INVALID, weekYearHeader));
        }

        final String year = matcher.group(2);
        final String week = matcher.group(1);
        return Result.of(year + (week.length() == 1 ? "0" + week : week));
    }

    public static Result<String> parseContractNumber(String contract) {
        if (isBlank(contract)) {
            return Result.of(contract);
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            return Result.errors(String.format(CONTRACT_NUMBER_INVALID, contract));
        }

        return Result.of(trim(matcher.group(1)));
    }

    public static Result<String> parseContractEffectiveFrom(String contract) {
        if (isBlank(contract)) {
            return Result.of(contract);
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            return Result.errors(String.format(CONTRACT_NUMBER_INVALID, contract));
        }

        return Result.of(matcher.group(3));
    }

    public static Result<String> parseContractEffectiveTo(String contract) {
        if (isBlank(contract)) {
            return Result.of(contract);
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            return Result.errors(String.format(CONTRACT_NUMBER_INVALID, contract));
        }

        return Result.of(matcher.group(4));
    }
}
