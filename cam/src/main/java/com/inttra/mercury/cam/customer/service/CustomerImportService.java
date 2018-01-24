package com.inttra.mercury.cam.customer.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.customer.CustomerExcelRow;
import com.inttra.mercury.cam.excel.customer.CustomerRecordParser;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

public class CustomerImportService {
    private static final double RECORDS_THRESHOLD = 1000;
    private static final Integer GLOBAL_ERROR = -1;
    private static final int HEADER_ROWS_COUNT = 1;

    private final CustomerRecordParser customerRecordParser = new CustomerRecordParser();

    public ImportResult importContracts(ExcelWorkbook workbook, User user) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() <= HEADER_ROWS_COUNT) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList("No rows to process.")));
        }

        List<ExcelRow> customerRows = excelRows.subList(HEADER_ROWS_COUNT, excelRows.size());

        if (customerRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()))));
        }

        List<ProcessedRecord<CustomerExcelRow>> parsedRecordsList = parseRows(customerRows);
        Map<Integer, List<String>> rowErrors = collectRowErrors(parsedRecordsList);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        //TODO: check for duplicated, resolve refs & save

        return new ImportResult(workbook.getUniqueId(), Collections.emptyMap());
    }

    private List<ProcessedRecord<CustomerExcelRow>> parseRows(List<ExcelRow> customerRows) {
        return customerRows.stream()
                .map(customerRecordParser::parse)
                .collect(toList());
    }

    private <T> Map<Integer, List<String>> collectRowErrors(List<ProcessedRecord<T>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, ProcessedRecord::getErrors));
    }
}
