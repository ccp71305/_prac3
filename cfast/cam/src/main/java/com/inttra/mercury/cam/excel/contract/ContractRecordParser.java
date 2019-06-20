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
import java.util.Map;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;

public class ContractRecordParser {

    private CommitmentRecordParser commitmentRecordParser = new CommitmentRecordParser();
    private TradeLaneExtractor tradeLaneExtractor = new TradeLaneExtractor();

    private final Map<StaticSpreadsheetColumn, Integer> columnMapping;
    private final int lastStaticHeaderColumnNumber;

    public ContractRecordParser(final Map<StaticSpreadsheetColumn, Integer> columnMapping) {
        this.columnMapping = columnMapping;
        lastStaticHeaderColumnNumber = columnMapping.values().stream().max(Integer::compareTo).orElseThrow(IllegalArgumentException::new);
    }


    public ProcessedRecord<ContractExcelRecord> parse(ExcelRow excelRow) {
        final ContractExcelRecord contractExcelRecord = new ContractExcelRecord();
        List<ErrorString> errors = new ArrayList<>();

        Integer scacColumnIndex = columnMapping.get(StaticSpreadsheetColumn.CARRIER_SCAC);
        if (scacColumnIndex != null) {
            String scacWithDescription = excelRow.getColumnValue(scacColumnIndex);
            ExcelDataParseUtil.getCarrierScac(scacWithDescription, errors).ifPresent(contractExcelRecord::setCarrierScac);
        } else {
            errors.add(ErrorString.wrap(ExcelErrorMessages.CARRIER_SCAC_COLUMN_NOT_PRESENT));
        }

        Integer contractIdColumnIndex = columnMapping.get(StaticSpreadsheetColumn.CONTRACT_ID);
        if (contractIdColumnIndex != null) {
            String contractNumber = excelRow.getColumnValue(contractIdColumnIndex);
            getContractNumber(contractNumber, errors).ifPresent(contractExcelRecord::setContractId);
        } else {
            errors.add(ErrorString.wrap(ExcelErrorMessages.CONTRACT_NOT_FOUND));
        }

        Integer effectiveFromColumnIndex = columnMapping.get(StaticSpreadsheetColumn.EFFECTIVE_FROM);
        if (effectiveFromColumnIndex != null) {
            Cell effectiveFromCell = excelRow.getCell(effectiveFromColumnIndex);
            Optional<LocalDate> effectiveFrom = ExcelDataParseUtil.getLocalDate(effectiveFromCell,
                    ExcelErrorMessages.EFFECTIVE_FROM_REQUIRED,
                    ExcelErrorMessages.EFFECTIVE_FROM_INVALID, errors);
            effectiveFrom.ifPresent(contractExcelRecord::setEffectiveFrom);
        } else {
            errors.add(ErrorString.wrap(ExcelErrorMessages.EFFECTIVE_FROM_COLUMN_NOT_PRESENT));
        }

        Integer effectiveUntilColumnIndex = columnMapping.get(StaticSpreadsheetColumn.EFFECTIVE_UNTIL);
        if (effectiveUntilColumnIndex != null) {
            Cell effectiveUntilCell = excelRow.getCell(effectiveUntilColumnIndex);
            Optional<LocalDate> effectiveUntil = ExcelDataParseUtil.getLocalDate(effectiveUntilCell,
                    ExcelErrorMessages.EFFECTIVE_UNTIL_REQUIRED,
                    ExcelErrorMessages.EFFECTIVE_UNTIL_INVALID, errors);
            effectiveUntil.ifPresent(contractExcelRecord::setEffectiveUntil);
        } else {
            errors.add(ErrorString.wrap(ExcelErrorMessages.EFFECTIVE_UNTIL_COLUMN_NOT_PRESENT));
        }

        Integer versionNumberColumnIndex = columnMapping.get(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER);
        if (versionNumberColumnIndex != null) {
            final String versionNumber = getFormattedString(excelRow, versionNumberColumnIndex);
            contractExcelRecord.setContractVersionNumber(versionNumber);
        }

        Integer commentColumnIndex = columnMapping.get(StaticSpreadsheetColumn.COMMENT);
        if (commentColumnIndex != null) {
            String comment = excelRow.getColumnValue(commentColumnIndex);
            contractExcelRecord.setComment(comment);
        }

        Integer tradeLaneColumnIndex = columnMapping.get(StaticSpreadsheetColumn.TRADELANE);
        if (tradeLaneColumnIndex != null) {
            String tradeLane = excelRow.getColumnValue(tradeLaneColumnIndex);
            tradeLaneExtractor.extract(tradeLane, errors).ifPresent(contractExcelRecord::setTradeLane);
        } else {
            errors.add(ErrorString.wrap(ExcelErrorMessages.TRADE_LANE_COLUMN_NOT_PRESENT));
        }

        Integer contractMQCColumnIndex = columnMapping.get(StaticSpreadsheetColumn.CONTRACT_MQC);
        if (contractMQCColumnIndex != null) {
            String contractMqcRaw = excelRow.getColumnValue(contractMQCColumnIndex);
            Optional<Integer> contractMqc = ExcelDataParseUtil.getMqc(contractMqcRaw, errors);
            contractMqc.ifPresent(contractExcelRecord::setContractMqc);
        }

        // TODO: Detect the beginning of the commitment headers to find the correct column number.
        contractExcelRecord.setCommitments(commitmentRecordParser.parseCommitments(
                excelRow, lastStaticHeaderColumnNumber, errors));

        return new ProcessedRecord<>(excelRow.getRowIndex(), contractExcelRecord, errors);
    }

    private String getFormattedString(ExcelRow excelRow, int columnIndex) {
        final List<Cell> cells = excelRow.getCells();
        return cells.get(columnIndex) == null ? null : cells.get(columnIndex).getW();
    }

    private Optional<String> getContractNumber(String contractNumber, List<ErrorString> errors) {
        if (StringUtils.isBlank(contractNumber) || !ExcelRegexp.CONTRACT_NUMBER_NO_DATES_REGEX.matcher(contractNumber).matches()) {
            errors.add(wrap(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumber));
            return Optional.empty();
        }
        return Optional.of(contractNumber);
    }
}
