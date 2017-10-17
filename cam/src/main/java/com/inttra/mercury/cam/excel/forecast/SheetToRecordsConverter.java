package com.inttra.mercury.cam.excel.forecast;

import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelWorksheet;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;

import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CODE_WITH_DESCRIPTION_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.CONTRACT_NUMBER_REGEX;
import static com.inttra.mercury.cam.excel.forecast.ForecastExcelRegexp.WEEK_YEAR_REGEX;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class SheetToRecordsConverter {

    private static final Predicate<List<Cell>> HAS_FILLED_COLUMNS = row -> row.size() > 0 &&
            row.stream().anyMatch(cell -> cell != null && isNotBlank(cell.getV()));

    public List<ForecastExcelRow> convert(ExcelWorksheet worksheet) {

        List<Cell> headers = worksheet.getCells().get(0);

        return worksheet.getCells().stream()
                .skip(1)
                .filter(HAS_FILLED_COLUMNS)
                .map(row -> {

                    ForecastExcelRow record = new ForecastExcelRow();

                    record.setCustomerName(getValue(row, ForecastExcelRow.Column.CUSTOMER_NAME));
                    record.setCustomerAlias(getValue(row, ForecastExcelRow.Column.CUSTOMER_ALIAS));
                    record.setPortOfLoad(getValue(row, ForecastExcelRow.Column.PORT_OF_LOAD));
                    record.setPortOfDischarge(getValue(row, ForecastExcelRow.Column.PORT_OF_DISCHARGE));

                    record.setAp1RateType(getValue(row, ForecastExcelRow.Column.AP1_RATE_TYPE));
                    record.setAp1CarrierScac(parseCarrierScac(getValue(row, ForecastExcelRow.Column.AP1_CARRIER)));
                    record.setAp1ContractNumber(parseContractNumber(getValue(row, ForecastExcelRow.Column.AP1_CONTRACT)));
                    record.setAp1ContractEffectiveFrom(parseContractEffectiveFrom(getValue(row, ForecastExcelRow.Column.AP1_CONTRACT)));
                    record.setAp1ContractEffectiveTo(parseContractEffectiveTo(getValue(row, ForecastExcelRow.Column.AP1_CONTRACT)));
                    record.setAp1PreferredService(getValue(row, ForecastExcelRow.Column.AP1_PREFERRED_SERVICE));

                    record.setAp2RateType(getValue(row, ForecastExcelRow.Column.AP2_RATE_TYPE));
                    record.setAp2CarrierScac(parseCarrierScac(getValue(row, ForecastExcelRow.Column.AP2_CARRIER)));
                    record.setAp2ContractNumber(parseContractNumber(getValue(row, ForecastExcelRow.Column.AP2_CONTRACT)));
                    record.setAp2ContractEffectiveFrom(parseContractEffectiveFrom(getValue(row, ForecastExcelRow.Column.AP2_CONTRACT)));
                    record.setAp2ContractEffectiveTo(parseContractEffectiveTo(getValue(row, ForecastExcelRow.Column.AP2_CONTRACT)));
                    record.setAp2PreferredService(getValue(row, ForecastExcelRow.Column.AP2_PREFERRED_SERVICE));

                    record.setAp3RateType(getValue(row, ForecastExcelRow.Column.AP3_RATE_TYPE));
                    record.setAp3CarrierScac(parseCarrierScac(getValue(row, ForecastExcelRow.Column.AP3_CARRIER)));
                    record.setAp3ContractNumber(parseContractNumber(getValue(row, ForecastExcelRow.Column.AP3_CONTRACT)));
                    record.setAp3ContractEffectiveFrom(parseContractEffectiveFrom(getValue(row, ForecastExcelRow.Column.AP3_CONTRACT)));
                    record.setAp3ContractEffectiveTo(parseContractEffectiveTo(getValue(row, ForecastExcelRow.Column.AP3_CONTRACT)));
                    record.setAp3PreferredService(getValue(row, ForecastExcelRow.Column.AP3_PREFERRED_SERVICE));

                    record.setComments(getValue(row, ForecastExcelRow.Column.COMMENTS));
                    record.setContainerType(parseContainerTypeCode(getValue(row, ForecastExcelRow.Column.CONTAINER_TYPE)));

                    Map<String, String> weekYearQuantity = new HashMap<>();
                    for (int i = ForecastExcelRow.Column.WEEK_YEAR_QUANTITY; i < row.size(); i++) {
                        String yearWeek = toYearWeekString(headers.get(i).getV());
                        Cell quantityCell = row.get(i);
                        if (quantityCell != null) {
                            String quantity = quantityCell.getV();
                            weekYearQuantity.put(yearWeek, quantity);
                        }
                    }

                    record.setWeekYearQuantity(weekYearQuantity);

                    return record;
                }).collect(toList());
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

    private String getValue(List<Cell> row, int columnIndex) {
        return row.get(columnIndex) == null ? "" : row.get(columnIndex).getV();
    }
}
