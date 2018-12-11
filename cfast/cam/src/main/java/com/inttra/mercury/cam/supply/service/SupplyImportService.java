package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.supply.ExcelRowToSupplyMapper;
import com.inttra.mercury.cam.excel.supply.SupplyExcelRow;
import com.inttra.mercury.cam.excel.supply.SupplyRecordParser;
import com.inttra.mercury.cam.supply.model.MultiSupply;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Singleton
public class SupplyImportService {
    private static final int RECORDS_THRESHOLD = 1000;
    private final SupplyRecordParser supplyRecordParser = new SupplyRecordParser();
    private final ExcelRowToSupplyMapper rowToSupplyMapper;
    private final SupplyService supplyService;
    private final ErrorMessagesService errorMessagesService;

    @Inject
    public SupplyImportService(ExcelRowToSupplyMapper rowToSupplyMapper, SupplyService supplyService, ErrorMessagesService errorMessagesService) {
        this.rowToSupplyMapper = rowToSupplyMapper;
        this.supplyService = supplyService;
        this.errorMessagesService = errorMessagesService;
    }

    public ImportResult importSupplies(ExcelWorkbook workbook, User user, TenantContext context) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() > RECORDS_THRESHOLD) {
            throw new ExcelRowsThresholdExceeded(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()));
        }

        ExcelRow weeksRow = excelRows.get(0);
        ExcelRow headersRow = excelRows.get(1);
        List<ExcelRow> multiSupplyRows = excelRows.subList(2, excelRows.size());

        List<ProcessedRecord<SupplyExcelRow>> parsedRecordsList = parseRows(weeksRow, headersRow, multiSupplyRows);
        Map<Integer, List<String>> rowErrors = collectRowErrors(context, parsedRecordsList);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        List<ProcessedRecord<MultiSupply>> convertedMultiSupplies = convertToMultiSupplies(user, parsedRecordsList);
        rowErrors = collectRowErrors(context, convertedMultiSupplies);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        rowErrors = saveMultiSupplies(context, convertedMultiSupplies);
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<ProcessedRecord<MultiSupply>> convertToMultiSupplies(User user, List<ProcessedRecord<SupplyExcelRow>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .map(record -> rowToSupplyMapper.convert(user, record))
                .collect(toList());
    }

    private List<ProcessedRecord<SupplyExcelRow>> parseRows(ExcelRow weeksRow, ExcelRow headersRow, List<ExcelRow> multiSupplyRows) {
        return multiSupplyRows.stream()
                .map(valueRow -> supplyRecordParser.parse(weeksRow, headersRow, valueRow))
                .collect(toList());
    }

    private Map<Integer, List<String>> saveMultiSupplies(TenantContext context, List<ProcessedRecord<MultiSupply>> convertedMultiSupplies) {
        Map<Integer, List<String>> rowErrors;
        convertedMultiSupplies.forEach(record -> {
            try {
                supplyService.save(record.getBean());
            } catch (ValidationException v) {
                record.getErrors().addAll(v.getErrors().stream()
                        .map(ErrorString::wrap)
                        .collect(Collectors.toList()));
            }
        });
        rowErrors = collectRowErrors(context, convertedMultiSupplies);
        return rowErrors;
    }

    private <T> Map<Integer, List<String>> collectRowErrors(TenantContext context, List<ProcessedRecord<T>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, (ProcessedRecord<?> record) -> record.getErrors().stream()
                        .map(msg -> errorMessagesService.formatError(context, msg))
                        .collect(toList())));
    }
}
