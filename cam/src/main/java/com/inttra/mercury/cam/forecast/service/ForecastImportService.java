package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.ExcelRowToForecastMapper;
import com.inttra.mercury.cam.excel.forecast.ForecastExcelRow;
import com.inttra.mercury.cam.excel.forecast.ForecastRecordParser;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.google.common.collect.ImmutableList.copyOf;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INTERNAL_ERROR;
import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class ForecastImportService {

    private static final int RECORDS_THRESHOLD = 1000;
    private static final int GLOBAL_ERROR = -1;

    private final ExcelRowToForecastMapper forecastMapper;
    private final ForecastExternalDataValidator forecastExternalDataValidator;
    private final ForecastExternalDataReceiver forecastExternalDataReceiver;
    private final ForecastRecordParser forecastRecordParser;
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final ForecastPersistenceHelper persistenceHelper;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Inject
    public ForecastImportService(ForecastPersistenceHelper persistenceHelper,
                                 ExcelRowToForecastMapper forecastMapper,
                                 ForecastExternalDataValidator forecastExternalDataValidator,
                                 ForecastExternalDataReceiver forecastExternalDataReceiver,
                                 ForecastRecordParser forecastRecordParser,
                                 NetworkParticipantServiceClient networkParticipantClient) {
        this.forecastMapper = forecastMapper;
        this.forecastExternalDataValidator = forecastExternalDataValidator;
        this.forecastExternalDataReceiver = forecastExternalDataReceiver;
        this.forecastRecordParser = forecastRecordParser;
        this.networkParticipantClient = networkParticipantClient;
        this.persistenceHelper = persistenceHelper;
    }

    public ImportResult importForecasts(ExcelWorkbook workbook, User user) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList(String.format("Maximum number of rows allowed %s, but was %s", RECORDS_THRESHOLD, excelRows.size()))));
        }

        Optional<Integer> globalParticipantId = getGlobalParticipantId(user.getCompanyId());

        if (!globalParticipantId.isPresent()) {
            return new ImportResult(workbook.getUniqueId(), singletonMap(GLOBAL_ERROR, singletonList("User lacks sufficient permissions to create forecasts.")));
        }

        ExcelRow headersRow = excelRows.get(0);
        List<ExcelRow> multiforecastRows = excelRows.subList(1, excelRows.size());

        List<ProcessedRecord<MultiForecast>> processedRecords = sheetToMultiForecasts(headersRow, multiforecastRows, user);

        Map<Integer, List<String>> rowErrors = collectProcessingErrors(processedRecords);

        if (rowErrors.isEmpty()) {
            processedRecords.forEach(record -> persistenceHelper.store(record.getBean(), user));
        }
        return new ImportResult(workbook.getUniqueId(), rowErrors);
    }

    private List<ProcessedRecord<MultiForecast>> sheetToMultiForecasts(ExcelRow headersRow, List<ExcelRow> multiForecastRows, User user) {

        Map<Integer, Result<MultiForecast>> rows = multiForecastRows.stream()
                .collect(toMap(ExcelRow::getRowIndex, row -> rowToMultiforecast(headersRow, row, user)));

        if (rows.values().stream().anyMatch(Result::isNotValid)) {
            return rows.entrySet().stream()
                    .map(row -> new ProcessedRecord<MultiForecast>(row.getKey(), null, row.getValue().getErrors())).collect(toList());
        }

        return rows.entrySet().stream()
                .map(row -> new ProcessedRecord<>(row.getKey(), row.getValue().get(), row.getValue().getErrors())).collect(toList());
    }

    private Result<MultiForecast> rowToMultiforecast(ExcelRow headersRow, ExcelRow row, User user) {
        Integer globalParticipantId = getGlobalParticipantId(user.getCompanyId()).get();

        Result<MultiForecast> multiForecastResult = parseMultiforecast(globalParticipantId, headersRow, row);

        if (multiForecastResult.isNotValid()) {
            return multiForecastResult;
        }

        MultiForecast multiForecast = multiForecastResult.get();
        List<String> errors = validateMultiforecast(multiForecast, user);

        if (errors.isEmpty()) {
            return Result.of(multiForecast);
        } else {
            return Result.errors(errors);
        }
    }

    private Map<Integer, List<String>> collectProcessingErrors(List<ProcessedRecord<MultiForecast>> processedMultiforecasts) {
        return processedMultiforecasts.stream()
                .filter(it -> !it.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, ProcessedRecord::getErrors));
    }

    private List<String> validateMultiforecast(MultiForecast multiForecast, User user) {
        try {
            ForecastExternalData externalData = forecastExternalDataReceiver.getForecastExternalData(
                    multiForecast.getDetails(),
                    user.getCompanyId());

            return validate(multiForecast, externalData);
        } catch (Exception e) {
            log.error("Unexpected error during validation or enrichment of forecast happened", e);
            return singletonList(INTERNAL_ERROR);
        }
    }

    private Result<MultiForecast> parseMultiforecast(Integer globalParticipantId, ExcelRow headersRow, ExcelRow valuesRow) {
        Result<ForecastExcelRow> parseResult = forecastRecordParser.parse(headersRow, valuesRow);
        if (parseResult.isPresent()) {
            return forecastMapper.convert(parseResult.get(), globalParticipantId);
        }
        return Result.errors(copyOf(parseResult.getErrors()));
    }

    private Optional<Integer> getGlobalParticipantId(Integer companyId) {
        try {
            return Optional.of(networkParticipantClient.getGlobalParticipantId(companyId));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private List<String> validate(MultiForecast multiForecast, ForecastExternalData externalData) {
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
}
