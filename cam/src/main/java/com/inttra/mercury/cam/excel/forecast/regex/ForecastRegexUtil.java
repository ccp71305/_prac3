package com.inttra.mercury.cam.excel.forecast.regex;

import com.inttra.mercury.cam.excel.forecast.ExcelConversionException;

import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.forecast.regex.ForecastExcelRegexp.WEEK_YEAR_REGEX;
import static org.apache.commons.lang3.StringUtils.isBlank;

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

    //'Wk34, 2017' -> '201734'
    public static String toYearWeekString(String weekYearHeader) {
        if (isBlank(weekYearHeader)) {
            return weekYearHeader;
        }

        Matcher matcher = WEEK_YEAR_REGEX.matcher(weekYearHeader);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong weak year header format: " + weekYearHeader);
        }

        return matcher.group(2) + matcher.group(1);
    }

    //'123456789111111' (05/10/17-05/10/17) -> '123456789111111'
    public static String parseContractNumber(String contract) {
        if (isBlank(contract)) {
            return contract;
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong contract format: " + contract);
        }

        return matcher.group(1);
    }

    //'123456789111111' (05/10/17-06/10/19) -> '05/10/17'
    public static String parseContractEffectiveFrom(String contract) {
        if (isBlank(contract)) {
            return contract;
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong contract format: " + contract);
        }

        return matcher.group(3);
    }

    //'123456789111111' (05/10/17-06/10/19) -> '06/10/19'
    public static String parseContractEffectiveTo(String contract) {
        if (isBlank(contract)) {
            return contract;
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong contract format: " + contract);
        }

        return matcher.group(4);
    }
}
