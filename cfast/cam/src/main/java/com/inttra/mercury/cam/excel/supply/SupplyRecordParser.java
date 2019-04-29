package com.inttra.mercury.cam.excel.supply;

import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.ContractNumber;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INTERNAL_ERROR;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CARRIER_SERVICE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_EMPTY_TRADELANE;
import static com.inttra.mercury.cam.excel.ExcelDataParseUtil.parseYearAndWeek;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.apache.commons.lang3.StringUtils.trim;
import static org.apache.commons.lang3.StringUtils.trimToNull;

public class SupplyRecordParser {

    public ProcessedRecord<SupplyExcelRow> parse(ExcelRow weekHeader, ExcelRow fieldHeader, ExcelRow valueRow) {
        final SupplyExcelRow row = new SupplyExcelRow();
        List<ErrorString> errors = new ArrayList<>();

        String scacWithDescription = valueRow.getColumnValue(SupplyExcelRow.Column.CARRIER_SCAC);
        ExcelDataParseUtil.getCarrierScac(scacWithDescription, errors).ifPresent(row::setCarrierScac);

        String contractNumberAndDates = valueRow.getColumnValue(SupplyExcelRow.Column.CONTRACT_ID);
        setContract(row, contractNumberAndDates, errors);

        setTradeLane(valueRow, row, errors);
        setCarrierService(valueRow, row, errors);
        row.setComments(trimToNull(valueRow.getColumnValue(SupplyExcelRow.Column.COMMENTS)));
        row.setPortOfLoadCode(trimToNull(valueRow.getColumnValue(SupplyExcelRow.Column.PORT_OF_LOAD_UNLOC)));

        final ArrayList<SupplyExcelRow.RateTypeWeekQty> weeklyQuantities = new ArrayList<>();
        for (int i = SupplyExcelRow.Column.WEEK_YEAR_QUANTITY; i < valueRow.getCells().size(); i++) {
            getTimetableItem(weekHeader, fieldHeader, valueRow, errors, i)
                    .ifPresent(weeklyQuantities::add);
        }
        if (weeklyQuantities.isEmpty()) {
            errors.add(wrap(ErrorMessages.NO_CONTAINERS_SCHEDULED));
        }
        row.setWeeklyQuantities(weeklyQuantities);
        return new ProcessedRecord<>(valueRow.getRowIndex(), row, errors);
    }

    private void setCarrierService(ExcelRow valueRow, SupplyExcelRow row, List<ErrorString> errors) {
        String carrierService = trim(valueRow.getColumnValue(SupplyExcelRow.Column.CARRIER_SERVICE_NAME));
        if (isBlank(carrierService)) {
            errors.add(wrap(INVALID_CARRIER_SERVICE, row.getCarrierScac()));
        } else {
            row.setCarrierServiceName(carrierService);
        }
    }

    private void setTradeLane(ExcelRow valueRow, SupplyExcelRow row, List<ErrorString> errors) {
        String tradeLane = trim(valueRow.getColumnValue(SupplyExcelRow.Column.TRADELANE));
        if (isBlank(tradeLane)) {
            errors.add(wrap(INVALID_EMPTY_TRADELANE, row.getTradeLane()));
        } else {
            row.setTradeLane(tradeLane);
        }
    }

    private Optional<SupplyExcelRow.RateTypeWeekQty> getTimetableItem(ExcelRow weekHeader, ExcelRow fieldHeader, ExcelRow valueRow, List<ErrorString> errors, int i) {
        OptionalInt qtyOpt = getQty(trim(valueRow.getColumnValue(i)), errors);
        if (qtyOpt.isPresent()) {
            String rateTypeRaw = fieldHeader.getColumnValue(i);
            Optional<RateType> rateType = ExcelDataParseUtil.getRateType(rateTypeRaw);
            if (rateType.isPresent()) {
                Optional<Integer> yearAndWeekOptional = getYearAndWeek(weekHeader, rateType.get(), i);
                if (yearAndWeekOptional.isPresent()) {
                    SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty = new SupplyExcelRow.RateTypeWeekQty(rateType.get(),
                            yearAndWeekOptional.get(), qtyOpt.getAsInt());
                    return Optional.of(rateTypeWeekQty);
                } else {
                    errors.add(wrap(INTERNAL_ERROR));
                }
            } else {
                errors.add(wrap(ExcelErrorMessages.RATE_TYPE_INVALID, rateTypeRaw));
            }

        }
        return Optional.empty();
    }

    private void setContract(SupplyExcelRow row, String contractNumberAndDates, List<ErrorString> errors) {
        if (isBlank(contractNumberAndDates)) {
            errors.add(wrap(ExcelErrorMessages.CONTRACT_NOT_FOUND));
            return;
        }
        try {
            ContractNumber contractNumber = ExcelDataParseUtil.parseContract(contractNumberAndDates);

            row.setContractNumber(contractNumber.getNumber());
            row.setContractFrom(contractNumber.getEffectiveFrom());
            row.setContractTo(contractNumber.getEffectiveUntil());
        } catch (Exception e) {
            errors.add(wrap(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumberAndDates));
        }
    }

    private OptionalInt getQty(String qty, List<ErrorString> errors) {
        if (isNotBlank(qty)) {
            try {
                int quantity = Integer.parseInt(qty);
                if (quantity == 0) {
                    return OptionalInt.of(0); // deletion marker
                }
                if (quantity < ContainerQuantity.MIN || quantity > ContainerQuantity.MAX) {
                    errors.add(wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
                }
                return OptionalInt.of(quantity);
            } catch (NumberFormatException e) {
                errors.add(wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
            }
        }
        return OptionalInt.empty();
    }

    private Optional<Integer> getYearAndWeek(ExcelRow weekHeader, RateType rateType, int i) {
        try {
            YearAndWeek yearAndWeek;
            if (RateType.FAK == rateType) {
                yearAndWeek = parseYearAndWeek(weekHeader.getColumnValue(i));
            } else if (RateType.NAC == rateType) {
                yearAndWeek = parseYearAndWeek(weekHeader.getColumnValue(i - 1));
            } else {
                return Optional.empty();
            }
            return Optional.of(yearAndWeek.toInt());
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
