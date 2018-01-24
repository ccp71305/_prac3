package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import com.inttra.mercury.cam.excel.contract.ContractRecordParser;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Singleton
public class ContractImportService {
    private static final int RECORDS_THRESHOLD = 1000;
    private static final int HEADER_SIZE = 2;
    public static final Integer GLOBAL_ERROR = -1;

    private final ContractService contractService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractRecordParser contractRecordParser;

    @Inject
    public ContractImportService(@NonNull ContractService contractService, @NonNull NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.contractService = contractService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractRecordParser = new ContractRecordParser();
    }

    public ImportResult importContracts(ExcelWorkbook workbook, User user) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()))));
        }

        List<ExcelRow> contractRows = collectSignificantRows(excelRows);

        List<ProcessedRecord<ContractExcelRow>> parsedRecords = parseRows(contractRows);
        Map<Integer, List<String>> rowErrors = collectRowErrors(parsedRecords);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        //TODO: implement mapper + validation

        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<ExcelRow> collectSignificantRows(List<ExcelRow> excelRows) {
        return excelRows.stream()
                .skip(HEADER_SIZE)
                .filter(row -> !row.getCells().stream().map(Cell::getV).allMatch(StringUtils::isBlank))
                .collect(toList());
    }

    private List<ProcessedRecord<ContractExcelRow>> parseRows(List<ExcelRow> contractRows) {
        return contractRows.stream()
                .map(contractRecordParser::parse)
                .collect(toList());
    }

    private <T> Map<Integer, List<String>> collectRowErrors(List<ProcessedRecord<T>> parsedRecords) {
        return parsedRecords.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, ProcessedRecord::getErrors));
    }
}
