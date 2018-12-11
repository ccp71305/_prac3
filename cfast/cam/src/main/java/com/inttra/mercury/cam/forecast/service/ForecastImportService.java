package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.mapper.MultiForecastMapper;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class ForecastImportService {

    private static final int RECORDS_THRESHOLD = 1000;
    private static final int GLOBAL_ERROR = -1;

    private final MultiForecastMapper multiForecastMapper;
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final ForecastPersistenceHelper persistenceHelper;
    private final ErrorMessagesService errorMessagesService;

    @Inject
    public ForecastImportService(ForecastPersistenceHelper persistenceHelper,
                                 MultiForecastMapper multiForecastMapper,
                                 NetworkParticipantServiceClient networkParticipantClient, ErrorMessagesService errorMessagesService) {
        this.multiForecastMapper = multiForecastMapper;
        this.networkParticipantClient = networkParticipantClient;
        this.persistenceHelper = persistenceHelper;
        this.errorMessagesService = errorMessagesService;
    }

    public ImportResult importForecasts(ExcelWorkbook workbook, TenantContext tenantContext) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()))));
        }

        Optional<Integer> globalParticipantId = getGlobalParticipantId(tenantContext.getCompanyId());

        if (!globalParticipantId.isPresent()) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList("User lacks sufficient permissions to create forecasts.")));
        }

        ExcelRow headersRow = excelRows.get(0);
        List<ExcelRow> multiforecastRows = excelRows.subList(1, excelRows.size());

        List<ProcessedRecord<MultiForecast>> processedRecords = sheetToMultiForecasts(headersRow, multiforecastRows, tenantContext);

        Map<Integer, List<String>> rowErrors = collectProcessingErrors(tenantContext, processedRecords);

        if (rowErrors.isEmpty()) {
            processedRecords.forEach(record -> persistenceHelper.store(record.getBean(), tenantContext));
        }
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<ProcessedRecord<MultiForecast>> sheetToMultiForecasts(ExcelRow headersRow, List<ExcelRow> multiForecastRows, TenantContext tenantContext) {

        Map<Integer, Result<MultiForecast>> rows = multiForecastRows.stream()
                .collect(toMap(ExcelRow::getRowIndex, row -> multiForecastMapper.map(row, headersRow, tenantContext)));

        if (rows.values().stream().anyMatch(Result::isFailure)) {
            return rows.entrySet().stream()
                    .map(row -> new ProcessedRecord<MultiForecast>(row.getKey(), null, row.getValue().getErrors())).collect(toList());
        }

        return rows.entrySet().stream()
                .map(row -> new ProcessedRecord<>(row.getKey(), row.getValue().get(), row.getValue().getErrors())).collect(toList());
    }

    private Map<Integer, List<String>> collectProcessingErrors(TenantContext tenantContext, List<ProcessedRecord<MultiForecast>> processedMultiforecasts) {
        return processedMultiforecasts.stream()
                .filter(it -> !it.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, (ProcessedRecord<?> record) -> record.getErrors().stream()
                        .map(msg -> errorMessagesService.formatError(tenantContext, msg))
                        .collect(toList())));
    }


    private Optional<Integer> getGlobalParticipantId(Integer companyId) {
        try {
            return Optional.of(networkParticipantClient.getGlobalParticipantId(companyId));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
