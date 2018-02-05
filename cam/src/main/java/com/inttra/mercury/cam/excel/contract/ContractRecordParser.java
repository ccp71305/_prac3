package com.inttra.mercury.cam.excel.contract;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelDateConverter;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRegexp;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class ContractRecordParser {
    public ProcessedRecord<ContractExcelRow> parse(ExcelRow valueRow) {
        final ContractExcelRow row = new ContractExcelRow();
        List<String> errors = new ArrayList<>();

        String scacWithDescription = valueRow.getColumnValue(ContractExcelRow.Column.CARRIER_SCAC);
        ExcelDataParseUtil.getCarrierScac(scacWithDescription, errors).ifPresent(row::setCarrierScac);

        String contractNumber = valueRow.getColumnValue(ContractExcelRow.Column.CONTRACT_ID);
        getContractNumber(contractNumber, errors).ifPresent(row::setContractId);

        Cell effectiveFromCell = valueRow.getCell(ContractExcelRow.Column.EFFECTIVE_FROM);
        getLocalDate(effectiveFromCell, ExcelErrorMessages.EFFECTIVE_FROM_INVALID , errors).ifPresent(row::setEffectiveFrom);

        Cell effectiveUntilCell = valueRow.getCell(ContractExcelRow.Column.EFFECTIVE_UNTIL);
        getLocalDate(effectiveUntilCell, ExcelErrorMessages.EFFECTIVE_UNTIL_INVALID, errors).ifPresent(row::setEffectiveUntil);

        String comment = valueRow.getColumnValue(ContractExcelRow.Column.COMMENT);
        row.setComment(comment);

        row.setCommitments(parseCommitments(valueRow, errors));

        return new ProcessedRecord<>(valueRow.getRowIndex(), row, errors);
    }

    private List<ContractExcelRow.Commitment> parseCommitments(ExcelRow valueRow, List<String> errors) {
        List<ContractExcelRow.Commitment> commitments = new ArrayList<>();
        for (int i = ContractExcelRow.Column.COMMENT + 1; i < valueRow.getCells().size(); i = i + 3) {
            String rateTypeRaw = valueRow.getColumnValue(i + ContractExcelRow.Commitment.RATE_TYPE);
            String mqcRaw = valueRow.getColumnValue(i + ContractExcelRow.Commitment.MQC);
            String accountAlias = valueRow.getColumnValue(i + ContractExcelRow.Commitment.ACCOUNT_ALIAS);
            if (Stream.of(rateTypeRaw, mqcRaw, accountAlias).allMatch(StringUtils::isBlank)) {
                continue;
            }

            ContractExcelRow.Commitment commitment = parseCommitment(rateTypeRaw, mqcRaw, accountAlias, errors);
            commitments.add(commitment);
        }
        if (commitments.isEmpty()) errors.add(ExcelErrorMessages.NO_TERMS);
        return commitments;
    }

    private ContractExcelRow.Commitment parseCommitment(String rateTypeRaw, String mqcRaw, String accountAlias, List<String> errors) {
        ContractExcelRow.Commitment term = new ContractExcelRow.Commitment();

        Optional<RateType> rateType = ExcelDataParseUtil.getRateType(rateTypeRaw);
        if (!rateType.isPresent()) {
            errors.add(ExcelErrorMessages.RATE_TYPE_INVALID);
        }
        rateType.ifPresent(term::setRateType);

        Optional<Integer> mqc = getMqc(mqcRaw);
        if (!mqc.isPresent()) {
            errors.add(ErrorMessages.CONTAINER_QUANTITY_INVALID);
        }
        mqc.ifPresent(term::setMqc);

        rateType.ifPresent(rt -> {
            if (rt.equals(RateType.NAC)) {
                if (StringUtils.isBlank(accountAlias)) {
                    errors.add(ExcelErrorMessages.NO_ACCOUNT_ALIAS);
                } else {
                    term.setAccountAlias(accountAlias);
                }
            }
        });

        return term;
    }

    private Optional<Integer> getMqc(String rawMqc) {
        if (StringUtils.isBlank(rawMqc)) {
            return Optional.empty();
        }
        try {
            Integer mqc = Integer.parseInt(rawMqc);
            return !(mqc >= ContainerQuantity.MIN && mqc <= ContainerQuantity.MAX) ? Optional.empty() : Optional.of(mqc);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<LocalDate> getLocalDate(Cell cell, String errorFormat, List<String> errors) {
        if (cell == null) {
            return Optional.empty();
        }
        try {
            if (cell.isNumber() && StringUtils.isNotBlank(cell.getV())) {
                return Optional.of(ExcelDateConverter.getLocalDate(Double.parseDouble(cell.getV())));
            }
            return Optional.ofNullable(ExcelDataParseUtil.toLocalDate(cell.getW()));
        } catch (Exception exception) {
            errors.add(String.format(errorFormat, cell.getW()));
            return Optional.empty();
        }
    }

    private Optional<String> getContractNumber(String contractNumber, List<String> errors) {
        if (StringUtils.isBlank(contractNumber) || !ExcelRegexp.CONTRACT_NUMBER_NO_DATES_REGEX.matcher(contractNumber).matches()) {
            errors.add(String.format(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumber));
            return Optional.empty();
        }
        return Optional.of(contractNumber);
    }
}
