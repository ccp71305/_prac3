package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import com.inttra.mercury.cam.excel.contract.ContractRecordParser;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    private static final Integer GLOBAL_ERROR = -1;
    private static final String CONTRACT_SHEET_NAME = "Contract Data Import";

    private final ContractImportMapperService contractImportMapperService;
    private final ContractService contractService;
    private final ContractRecordParser contractRecordParser = new ContractRecordParser();

    @Inject
    public ContractImportService(@NonNull ContractService contractService, @NonNull ContractImportMapperService contractImportMapperService) {
        this.contractService = contractService;
        this.contractImportMapperService = contractImportMapperService;
    }

    public ImportResult importContracts(ExcelWorkbook workbook, User user) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        if (!excelWorksheet.getSheetName().equals(CONTRACT_SHEET_NAME)) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(ErrorMessages.INCORRECT_WORKSHEET)));
        }

        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);
        if (excelRows.size() <= HEADER_SIZE) {
            return new ImportResult(workbook.getUniqueId(),
                    singletonMap(GLOBAL_ERROR, singletonList(ExcelErrorMessages.NO_DATA_TO_IMPORT)));
        }

        if (excelRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(String.format(ExcelErrorMessages.TOO_MANY_RECORDS, excelRows.size(), RECORDS_THRESHOLD))));
        }

        List<ExcelRow> contractRows = collectSignificantRows(excelRows);

        List<ProcessedRecord<ContractExcelRow>> parsedRecords = parseRows(contractRows);
        Map<Integer, List<String>> rowErrors = collectErrors(parsedRecords);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(user, parsedRecords);
        rowErrors = collectErrors(contracts);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        checkOnAlreadyExistingContracts(contracts);
        rowErrors = collectErrors(contracts);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        contractService.saveAll(contracts.stream().map(ProcessedRecord::getBean).collect(toList()));

        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private void checkOnAlreadyExistingContracts(List<ProcessedRecord<Contract>> contracts) {
        List<String> contractIds = contracts.stream()
                .map(ProcessedRecord::getBean)
                .map(Contract::getUniqueId)
                .collect(toList());
        Set<Contract> existingContracts = new HashSet<>(contractService.getContractsByIds(contractIds));
        contracts.forEach(contract ->
        {
            if (existingContracts.contains(contract.getBean())) {
                contract.getErrors().add(ErrorMessages.CONTRACT_ALREADY_EXISTS);
            }
        });
    }

    private List<ExcelRow> collectSignificantRows(List<ExcelRow> excelRows) {
        return excelRows.stream()
                .skip(HEADER_SIZE)
                .filter(row -> !row.isEmpty())
                .collect(toList());
    }

    private List<ProcessedRecord<ContractExcelRow>> parseRows(List<ExcelRow> contractRows) {
        return contractRows.stream()
                .map(contractRecordParser::parse)
                .collect(toList());
    }

    private <T> Map<Integer, List<String>> collectErrors(List<ProcessedRecord<T>> parsedRecords) {
        return parsedRecords.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, ProcessedRecord::getErrors));
    }
}
