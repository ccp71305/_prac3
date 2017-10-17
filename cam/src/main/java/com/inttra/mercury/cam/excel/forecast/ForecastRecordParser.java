package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.cam.excel.ExcelRow;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.WEEK_YEAR_REGEX;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class ForecastRecordParser {

    private static final String DEFAULT_STRING = "";

    public ForecastExcelRow parse(ExcelRow headers, ExcelRow valuesRow) {

        ForecastExcelRow record = new ForecastExcelRow();

        record.setCustomerName(valuesRow.getColumnValue(ForecastExcelRow.Column.CUSTOMER_NAME, DEFAULT_STRING));
        record.setCustomerAlias(valuesRow.getColumnValue(ForecastExcelRow.Column.CUSTOMER_ALIAS, DEFAULT_STRING));
        record.setPortOfLoad(valuesRow.getColumnValue(ForecastExcelRow.Column.PORT_OF_LOAD, DEFAULT_STRING));
        record.setPortOfDischarge(valuesRow.getColumnValue(ForecastExcelRow.Column.PORT_OF_DISCHARGE, DEFAULT_STRING));

        record.setAp1RateType(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_RATE_TYPE, DEFAULT_STRING));
        record.setAp1CarrierScac(parseCarrierScac(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_CARRIER, DEFAULT_STRING)));
        record.setAp1ContractNumber(parseContractNumber(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1ContractEffectiveFrom(parseContractEffectiveFrom(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1ContractEffectiveTo(parseContractEffectiveTo(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1PreferredService(valuesRow.getColumnValue(ForecastExcelRow.Column.AP1_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setAp2RateType(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_RATE_TYPE, DEFAULT_STRING));
        record.setAp2CarrierScac(parseCarrierScac(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_CARRIER, DEFAULT_STRING)));
        record.setAp2ContractNumber(parseContractNumber(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2ContractEffectiveFrom(parseContractEffectiveFrom(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2ContractEffectiveTo(parseContractEffectiveTo(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2PreferredService(valuesRow.getColumnValue(ForecastExcelRow.Column.AP2_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setAp3RateType(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_RATE_TYPE, DEFAULT_STRING));
        record.setAp3CarrierScac(parseCarrierScac(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_CARRIER, DEFAULT_STRING)));
        record.setAp3ContractNumber(parseContractNumber(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3ContractEffectiveFrom(parseContractEffectiveFrom(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3ContractEffectiveTo(parseContractEffectiveTo(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3PreferredService(valuesRow.getColumnValue(ForecastExcelRow.Column.AP3_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setComments(valuesRow.getColumnValue(ForecastExcelRow.Column.COMMENTS, DEFAULT_STRING));
        record.setContainerType(parseContainerTypeCode(valuesRow.getColumnValue(ForecastExcelRow.Column.CONTAINER_TYPE, DEFAULT_STRING)));

        Map<String, String> weekYearQuantity = new HashMap<>();
        for (int i = ForecastExcelRow.Column.WEEK_YEAR_QUANTITY; i < valuesRow.getCells().size(); i++) {
            String yearWeek = toYearWeekString(headers.getColumnValue(i));
            String quantity = valuesRow.getColumnValue(i);
            if (quantity != null) {
                weekYearQuantity.put(yearWeek, quantity);
            }
        }

        record.setWeekYearQuantity(weekYearQuantity);

        return record;
    }

    private String parseCarrierScac(String carrierRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(carrierRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return carrierRawStr;
    }

    private String parseContainerTypeCode(String containerRawStr) {
        Matcher matcher = CODE_WITH_DESCRIPTION_REGEX.matcher(containerRawStr);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return containerRawStr;
    }

    //'Wk34, 2017' -> '201734'
    private String toYearWeekString(String weekYearHeader) {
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
    private String parseContractNumber(String contract) {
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
    private String parseContractEffectiveFrom(String contract) {
        if (isBlank(contract)) {
            return contract;
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong contract format: " + contract);
        }

        return matcher.group(2);
    }

    //'123456789111111' (05/10/17-06/10/19) -> '06/10/19'
    private String parseContractEffectiveTo(String contract) {
        if (isBlank(contract)) {
            return contract;
        }

        Matcher matcher = CONTRACT_NUMBER_REGEX.matcher(contract);
        if (!matcher.find()) {
            throw new ExcelConversionException("Unable to proceed due to wrong contract format: " + contract);
        }

        return matcher.group(3);
    }
}
