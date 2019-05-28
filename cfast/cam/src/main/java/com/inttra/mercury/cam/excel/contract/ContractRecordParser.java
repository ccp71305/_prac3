package com.inttra.mercury.cam.excel.contract;

import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRegexp;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.TradeLaneExtractor;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;

public class ContractRecordParser {

    private CommitmentRecordParser commitmentRecordParser = new CommitmentRecordParser();
    private TradeLaneExtractor tradeLaneExtractor = new TradeLaneExtractor();

    public ProcessedRecord<ContractExcelRecord> parse(ExcelRow excelRow) {
        final ContractExcelRecord contractExcelRecord = new ContractExcelRecord();
        List<ErrorString> errors = new ArrayList<>();

        String scacWithDescription = excelRow.getColumnValue(ContractExcelRecord.Column.CARRIER_SCAC);
        ExcelDataParseUtil.getCarrierScac(scacWithDescription, errors).ifPresent(contractExcelRecord::setCarrierScac);

        String contractNumber = excelRow.getColumnValue(ContractExcelRecord.Column.CONTRACT_ID);
        getContractNumber(contractNumber, errors).ifPresent(contractExcelRecord::setContractId);

        Cell effectiveFromCell = excelRow.getCell(ContractExcelRecord.Column.EFFECTIVE_FROM);
        Optional<LocalDate> effectiveFrom = ExcelDataParseUtil.getLocalDate(effectiveFromCell,
                ExcelErrorMessages.EFFECTIVE_FROM_REQUIRED,
                ExcelErrorMessages.EFFECTIVE_FROM_INVALID, errors);
        effectiveFrom.ifPresent(contractExcelRecord::setEffectiveFrom);

        Cell effectiveUntilCell = excelRow.getCell(ContractExcelRecord.Column.EFFECTIVE_UNTIL);
        Optional<LocalDate> effectiveUntil = ExcelDataParseUtil.getLocalDate(effectiveUntilCell,
                ExcelErrorMessages.EFFECTIVE_UNTIL_REQUIRED,
                ExcelErrorMessages.EFFECTIVE_UNTIL_INVALID, errors);
        effectiveUntil.ifPresent(contractExcelRecord::setEffectiveUntil);

        String comment = excelRow.getColumnValue(ContractExcelRecord.Column.COMMENT);
        contractExcelRecord.setComment(comment);

        String tradeLane = excelRow.getColumnValue(ContractExcelRecord.Column.TRADELANE);
        tradeLaneExtractor.extract(tradeLane, errors).ifPresent(contractExcelRecord::setTradeLane);

        String contractMqcRaw = excelRow.getColumnValue(ContractExcelRecord.Column.CONTRACT_MQC);
        Optional<Integer> contractMqc = ExcelDataParseUtil.getMqc(contractMqcRaw, errors);
        contractMqc.ifPresent(contractExcelRecord::setContractMqc);

        contractExcelRecord.setCommitments(commitmentRecordParser.parseCommitments(excelRow, errors));

        return new ProcessedRecord<>(excelRow.getRowIndex(), contractExcelRecord, errors);
    }

    private Optional<String> getContractNumber(String contractNumber, List<ErrorString> errors) {
        if (StringUtils.isBlank(contractNumber) || !ExcelRegexp.CONTRACT_NUMBER_NO_DATES_REGEX.matcher(contractNumber).matches()) {
            errors.add(wrap(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumber));
            return Optional.empty();
        }
        return Optional.of(contractNumber);
    }
}
