package com.inttra.mercury.cam.contract.service;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractHeaderMapper;
import com.inttra.mercury.cam.excel.contract.ContractRecordParser;
import com.inttra.mercury.cam.excel.contract.StaticSpreadsheetColumn;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

@Slf4j
@Singleton
public class ContractImportService {
    private static final int RECORDS_THRESHOLD = 1000;
    private static final int HEADER_SIZE = 2;
    private static final int GLOBAL_ERROR = -1;
    private static final String CONTRACT_SHEET_NAME = "Contract Data Import";
    private static final String CONTRACT_VERSION = "2.0";
    private static final String CONTRACT_VERSION_NAME = "Version";

    private final ContractHeaderMapper contractHeaderMapper;
    private final ContractImportMapper contractImportMapper;
    private final ContractService contractService;
    private final ErrorMessagesService errorMessagesService;

    @Inject
    public ContractImportService(
            ContractService contractService,
            ContractHeaderMapper contractHeaderMapper,
            ContractImportMapper contractImportMapper,
            ErrorMessagesService errorMessagesService) {
        this.contractService = contractService;
        this.contractHeaderMapper = contractHeaderMapper;
        this.contractImportMapper = contractImportMapper;
        this.errorMessagesService = errorMessagesService;
    }

    public ImportResult importContracts(ExcelWorkbook excelWorkbook, TenantContext context) {
        final List<ExcelWorksheet> worksheets = excelWorkbook.getWorksheets();
        if (worksheets == null || worksheets.isEmpty()) {
            return new ImportResult(excelWorkbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(ExcelErrorMessages.NO_DATA_TO_IMPORT)));
        }
        ExcelWorksheet excelWorksheet = worksheets.get(0);

        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);
        if (excelRows.size() <= HEADER_SIZE) {
            return new ImportResult(excelWorkbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(ExcelErrorMessages.NO_DATA_TO_IMPORT)));
        }

        if (excelRows.size() - HEADER_SIZE > RECORDS_THRESHOLD) {
            return new ImportResult(excelWorkbook.getUniqueId(),
                    singletonMap(GLOBAL_ERROR, singletonList(String.format(ExcelErrorMessages.TOO_MANY_RECORDS, excelRows.size(), RECORDS_THRESHOLD))));
        }

        final List<String> headerErrors = new ArrayList<>();
        final Map<StaticSpreadsheetColumn, Integer> columnMapping = contractHeaderMapper.getColumnMapping(
                excelRows, HEADER_SIZE - 1, headerErrors);
        if (!headerErrors.isEmpty()) {
            return new ImportResult(excelWorkbook.getUniqueId(), ImmutableMap.of(HEADER_SIZE, headerErrors));
        }

        List<ProcessedRecord<Contract>> contracts = parseAndMapExcelRows(excelRows, columnMapping, context);
        Map<Integer, List<String>> rowErrors = collectErrors(context, contracts);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(excelWorkbook.getUniqueId(), rowErrors);
        }

        checkForDuplicateContracts(contracts);
        checkForAlreadyExistingContracts(contracts);
        rowErrors = collectErrors(context, contracts);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(excelWorkbook.getUniqueId(), rowErrors);
        }

        contractService.saveAll(context, contracts.stream().map(ProcessedRecord::getBean).collect(toList()));

        return new ImportResult(excelWorkbook.getUniqueId(), rowErrors);
    }

    private void checkForDuplicateContracts(List<ProcessedRecord<Contract>> contracts) {
        Map<String, List<ProcessedRecord<Contract>>> recordsByKey = contracts.stream()
                .collect(Collectors.groupingBy(record -> record.getBean().constructPrimaryKey()));

        for (List<ProcessedRecord<Contract>> duplicateContracts : recordsByKey.values()) {
            if (duplicateContracts.size() <= 1) continue;

            String duplicateRows = duplicateContracts.stream()
                    .skip(1)
                    .map(ProcessedRecord::getRowIndex)
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            duplicateContracts.get(0).getErrors().add(wrap(ErrorMessages.DUPLICATE_CONTRACTS, duplicateRows));
        }
    }

    private void checkForAlreadyExistingContracts(List<ProcessedRecord<Contract>> contracts) {
        List<String> contractIds = contracts.stream()
                .map(ProcessedRecord::getBean)
                .map(Contract::getUniqueId)
                .collect(toList());
        Set<String> existingContracts = contractService.getContractsByIds(contractIds)
                .stream().map(Contract::getUniqueId).collect(toSet());
        contracts.forEach(contract -> {
            if (existingContracts.contains(contract.getBean().getUniqueId())) {
                contract.getErrors().add(wrap(ErrorMessages.CONTRACT_ALREADY_EXISTS));
            }
        });
    }

    private List<ProcessedRecord<Contract>> parseAndMapExcelRows(
            final List<ExcelRow> excelRows, final Map<StaticSpreadsheetColumn, Integer> columnMapping, final TenantContext user) {
        final ContractRecordParser contractRecordParser = new ContractRecordParser(columnMapping);
        return excelRows.stream()
                .skip(HEADER_SIZE)
                .filter(row -> !row.isEmpty())
                .map(contractRecordParser::parse)
                .map(contractExcelRow -> {
                    if (contractExcelRow.getErrors().isEmpty()) {
                        return contractImportMapper.map(contractExcelRow);
                    } else {
                        return new ProcessedRecord<>(contractExcelRow.getRowIndex(), new Contract(), contractExcelRow.getErrors());
                    }
                })
                .collect(toList());
    }

    private <T> Map<Integer, List<String>> collectErrors(TenantContext context, List<ProcessedRecord<T>> processedRecords) {
        return processedRecords.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, (ProcessedRecord<?> record) -> record.getErrors().stream()
                        .map(key -> errorMessagesService.formatError(context, key))
                        .collect(toList())));
    }
}
