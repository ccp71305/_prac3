package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.forecast.ExcelConversionException;
import com.inttra.mercury.cam.excel.forecast.ForecastExcelRow;
import com.inttra.mercury.cam.excel.forecast.RecordToForecastConverter;
import com.inttra.mercury.cam.excel.forecast.SheetToRecordsConverter;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.toList;

public class ForecastImportService {

    private final ForecastDao forecastDao;
    private final AuditService auditService;
    private final RecordToForecastConverter recordToForecastConverter;
    private final ForecastEnricher forecastEnricher;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;

    private final SheetToRecordsConverter sheetToRecordsConverter = new SheetToRecordsConverter();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Inject
    public ForecastImportService(ForecastDao forecastDao,
                                 AuditService auditService,
                                 RecordToForecastConverter recordToForecastConverter,
                                 ForecastEnricher forecastEnricher,
                                 ForecastExternalDataValidator forecastExternalDataValidator,
                                 ForecastExternalDataReceiver forecastExternalDataReceiver) {
        this.forecastDao = forecastDao;
        this.auditService = auditService;
        this.recordToForecastConverter = recordToForecastConverter;
        this.forecastEnricher = forecastEnricher;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
    }

    public ImportResult importForecasts(ExcelWorkbook workbook, User user) throws NetworkParticipantNotFoundException {
        List<MultiForecast> multiForecasts = excelRowsToMultiforecasts(workbook, user);

        Map<Integer, List<String>> rowErrors = new HashMap<>();

        List<Forecast> validForecasts = new LinkedList<>();

        for (int i = 0; i < multiForecasts.size(); i++) {
            int rowIndex = i + 1;

            try {
                MultiForecast multiForecast = multiForecasts.get(i);
                ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(
                        multiForecast.getDetails(),
                        user.getCompanyId());

                List<String> validationErrors = validate(multiForecast, externalData);

                if (!validationErrors.isEmpty()) {
                    rowErrors.put(rowIndex, validationErrors);
                } else {
                    List<Forecast> forecasts = multiForecast.toSingleWeekForecasts();
                    enrichForecasts(forecasts, externalData, user);
                    validForecasts.addAll(forecasts);
                }
            } catch (ExcelConversionException e) {
                rowErrors.put(rowIndex, Collections.singletonList(e.getMessage()));
            }
        }

        if (rowErrors.isEmpty()) {
            forecastDao.saveAll(validForecasts);
        }
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<MultiForecast> excelRowsToMultiforecasts(ExcelWorkbook workbook, User user) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);

        List<ForecastExcelRow> forecastRows = sheetToRecordsConverter.convert(excelWorksheet);
        return forecastRows.stream()
                .map(row -> recordToForecastConverter.convert(row, user)).collect(toList());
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
