package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.forecast.ExcelRowToForecastMapper;
import com.inttra.mercury.cam.excel.forecast.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.forecast.ForecastExcelRow;
import com.inttra.mercury.cam.excel.forecast.ForecastRecordParser;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

public class ForecastImportService {

    private static final int RECORDS_THRESHOLD = 1000;

    private final ForecastDao forecastDao;
    private final AuditService auditService;
    private final ExcelRowToForecastMapper forecastMapper;
    private final ForecastEnricher forecastEnricher;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;

    private final ForecastRecordParser forecastRecordParser = new ForecastRecordParser();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Inject
    public ForecastImportService(ForecastDao forecastDao,
                                 AuditService auditService,
                                 ExcelRowToForecastMapper forecastMapper,
                                 ForecastEnricher forecastEnricher,
                                 ForecastExternalDataValidator forecastExternalDataValidator,
                                 ForecastExternalDataReceiver forecastExternalDataReceiver) {
        this.forecastDao = forecastDao;
        this.auditService = auditService;
        this.forecastMapper = forecastMapper;
        this.forecastEnricher = forecastEnricher;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
    }

    public ImportResult importForecasts(ExcelWorkbook workbook, User user) throws NetworkParticipantNotFoundException {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);

        List<ExcelRow> excelRows = getFilledExcelRows(excelWorksheet);

        if (excelRows.size() > RECORDS_THRESHOLD) {
            throw new ExcelRowsThresholdExceeded(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()));
        }

        ExcelRow headersRow = excelRows.get(0);
        List<ExcelRow> multiforecastRows = excelRows.subList(1, excelRows.size());

        List<ProcessedRecord> processedRecords = processRecords(headersRow, multiforecastRows, user);

        Map<Integer, List<String>> rowErrors = collectProcessingErrors(processedRecords);

        if (rowErrors.isEmpty()) {
            store(processedRecords, user);
        }
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<ProcessedRecord> processRecords(ExcelRow headersRow, List<ExcelRow> multiforecastRows, User user) throws NetworkParticipantNotFoundException {
        List<ProcessedRecord> processedRecords = new LinkedList<>();

        for (int i = 0; i < multiforecastRows.size(); i++) {
            int rowIndex = i + 1;
            try {
                MultiForecast multiForecast = parseMultiforecast(user, headersRow, multiforecastRows.get(i));
                ProcessedRecord processedRecord = processMultiforecast(rowIndex, multiForecast, user);
                processedRecords.add(processedRecord);
            } catch (Exception e) {
                ProcessedRecord processedRecord = new ProcessedRecord(rowIndex, singletonList(e.getMessage()));
                processedRecords.add(processedRecord);
            }
        }
        return processedRecords;
    }

    private void store(List<ProcessedRecord> processedMultiforecasts, User user) throws NetworkParticipantNotFoundException {
        List<MultiForecast> multiForecasts = processedMultiforecasts.stream()
                .map(ProcessedRecord::getMultiForecast).collect(toList());

        for (MultiForecast multiForecast : multiForecasts) {
            List<Forecast> forecasts = multiForecast.toSingleWeekForecasts();
            ForecastExternalData forecastExternalData = forecastExternalDataReceiver.getForecastExternalData(multiForecast.getDetails(), user.getCompanyId());
            enrichForecasts(forecasts, forecastExternalData, user);
            forecastDao.saveAll(forecasts);
        }
    }

    private Map<Integer, List<String>> collectProcessingErrors(List<ProcessedRecord> processedMultiforecasts) {
        return processedMultiforecasts.stream()
                .filter(it -> !it.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, ProcessedRecord::getErrors));
    }

    private ProcessedRecord processMultiforecast(int rowIndex, MultiForecast multiForecast, User user) throws NetworkParticipantNotFoundException {
        ProcessedRecord result = new ProcessedRecord(rowIndex, multiForecast);
        try {
            ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(
                    multiForecast.getDetails(),
                    user.getCompanyId());

            List<String> validationErrors = validate(multiForecast, externalData);
            result.setErrors(validationErrors);
        } catch (Exception e) {
            result.setErrors(singletonList("Can't resolve input data: " + e.getMessage()));
        }
        return result;
    }

    private MultiForecast parseMultiforecast(User user, ExcelRow headersRow, ExcelRow valuesRow) {
        ForecastExcelRow row = forecastRecordParser.parse(headersRow, valuesRow);
        return forecastMapper.convert(row, user);
    }

    private List<ExcelRow> getFilledExcelRows(ExcelWorksheet excelWorksheet) {
        List<ExcelRow> rows = new LinkedList<>();
        for (List<Cell> cells : excelWorksheet.getCells()) {
            ExcelRow row = ExcelRow.fromCells(cells);
            if (row.isEmpty()) {
                return rows;
            } else {
               rows.add(row);
            }
        }
        return rows;
    }

    private List<String> validate(MultiForecast multiForecast, ForecastExternalData externalData) throws NetworkParticipantNotFoundException {
        List<String> beanConstraintViolations = performBeanValidations(multiForecast);
        List<String> dataIntegrityViolations = Collections.emptyList();

        if (beanConstraintViolations.isEmpty()) {
            dataIntegrityViolations = performDataIntegrityValidation(multiForecast, externalData);
        }

        List<String> validationErrors = new ArrayList<>();

        validationErrors.addAll(beanConstraintViolations);
        validationErrors.addAll(dataIntegrityViolations);
        return validationErrors;
    }

    private List<String> performDataIntegrityValidation(MultiForecast multiForecast, ForecastExternalData externalData) {
        try {
            forecastExternalDataValidator.validate(multiForecast.getDetails(), externalData);
        } catch (ValidationException e) {
            return e.getErrors();
        }

        return Collections.emptyList();
    }

    private List<String> performBeanValidations(MultiForecast multiForecast) {
        Set<ConstraintViolation<MultiForecast>> violations = validator.validate(multiForecast);
        return violations.stream().map(v -> v.getPropertyPath() + " " + v.getMessage()).collect(toList());
    }

    private void enrichForecasts(List<Forecast> forecasts, ForecastExternalData externalData, User user) throws NetworkParticipantNotFoundException {

        for (Forecast forecast : forecasts) {
            forecastEnricher.enrichWithExternalData(forecast, externalData);
            forecast.setAudit(auditService.generateAudit(forecast, user));
        }
    }
}
