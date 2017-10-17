package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.cam.excel.ExcelRow;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.WEEK_YEAR_REGEX;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class SheetToRecordsConverter {

    private static final String DEFAULT_STRING = "";

    public ForecastExcelRow convert(ExcelRow headers, ExcelRow values) {

        ForecastExcelRow record = new ForecastExcelRow();

        record.setCustomerName(values.getColumnValue(ForecastExcelRow.Column.CUSTOMER_NAME, DEFAULT_STRING));
        record.setCustomerAlias(values.getColumnValue(ForecastExcelRow.Column.CUSTOMER_ALIAS, DEFAULT_STRING));
        record.setPortOfLoad(values.getColumnValue(ForecastExcelRow.Column.PORT_OF_LOAD, DEFAULT_STRING));
        record.setPortOfDischarge(values.getColumnValue(ForecastExcelRow.Column.PORT_OF_DISCHARGE, DEFAULT_STRING));

        record.setAp1RateType(values.getColumnValue(ForecastExcelRow.Column.AP1_RATE_TYPE, DEFAULT_STRING));
        record.setAp1CarrierScac(parseCarrierScac(values.getColumnValue(ForecastExcelRow.Column.AP1_CARRIER, DEFAULT_STRING)));
        record.setAp1ContractNumber(parseContractNumber(values.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1ContractEffectiveFrom(parseContractEffectiveFrom(values.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1ContractEffectiveTo(parseContractEffectiveTo(values.getColumnValue(ForecastExcelRow.Column.AP1_CONTRACT, DEFAULT_STRING)));
        record.setAp1PreferredService(values.getColumnValue(ForecastExcelRow.Column.AP1_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setAp2RateType(values.getColumnValue(ForecastExcelRow.Column.AP2_RATE_TYPE, DEFAULT_STRING));
        record.setAp2CarrierScac(parseCarrierScac(values.getColumnValue(ForecastExcelRow.Column.AP2_CARRIER, DEFAULT_STRING)));
        record.setAp2ContractNumber(parseContractNumber(values.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2ContractEffectiveFrom(parseContractEffectiveFrom(values.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2ContractEffectiveTo(parseContractEffectiveTo(values.getColumnValue(ForecastExcelRow.Column.AP2_CONTRACT, DEFAULT_STRING)));
        record.setAp2PreferredService(values.getColumnValue(ForecastExcelRow.Column.AP2_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setAp3RateType(values.getColumnValue(ForecastExcelRow.Column.AP3_RATE_TYPE, DEFAULT_STRING));
        record.setAp3CarrierScac(parseCarrierScac(values.getColumnValue(ForecastExcelRow.Column.AP3_CARRIER, DEFAULT_STRING)));
        record.setAp3ContractNumber(parseContractNumber(values.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3ContractEffectiveFrom(parseContractEffectiveFrom(values.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3ContractEffectiveTo(parseContractEffectiveTo(values.getColumnValue(ForecastExcelRow.Column.AP3_CONTRACT, DEFAULT_STRING)));
        record.setAp3PreferredService(values.getColumnValue(ForecastExcelRow.Column.AP3_PREFERRED_SERVICE, DEFAULT_STRING));

        record.setComments(values.getColumnValue(ForecastExcelRow.Column.COMMENTS, DEFAULT_STRING));
        record.setContainerType(parseContainerTypeCode(values.getColumnValue(ForecastExcelRow.Column.CONTAINER_TYPE, DEFAULT_STRING)));

        Map<String, String> weekYearQuantity = new HashMap<>();
        for (int i = ForecastExcelRow.Column.WEEK_YEAR_QUANTITY; i < values.getCells().size(); i++) {
            String yearWeek = toYearWeekString(headers.getColumnValue(i));
            String quantity = values.getColumnValue(i);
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
