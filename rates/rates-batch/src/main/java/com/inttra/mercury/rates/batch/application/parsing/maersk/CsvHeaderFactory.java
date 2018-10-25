package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Slf4j
public class CsvHeaderFactory {
    public static final String REQUIRED_COLUMNS_NOT_PRESENT_ERROR = "Not all of the required requiredColumns are present in the header";
    public static final String MIN_ONE_CONTAINER_ERROR = "At least one container column needs to be present in the header";
    private static final String DELIMITER = ";";

    private final CsvColumns csvColumns = new CsvColumns();

    public Result<CsvHeader> fromString(String header) {
        if (StringUtils.isBlank(header)) {
            return Result.failure("The header cannot be created from an empty string");
        }

        List<String> tokenizedHeader = tokenize(header);
        CsvHeader csvHeader = parseHeaderFrom(tokenizedHeader);

        Result<Void> validationResult = validateNecessaryColumnsArePresent(csvHeader);
        if (validationResult.isFailure()) {
            return Result.failure(validationResult.getErrors());
        }

        return Result.success(csvHeader);
    }

    private List<String> tokenize(String header) {
        return Arrays.stream(header.split(DELIMITER))
                .map(String::trim)
                .collect(toList());
    }

    private CsvHeader parseHeaderFrom(List<String> tokenizedHeader) {
        List<CsvColumnWithIndex> columnsWithIndex = new ArrayList<>();

        for (int index = 0; index < tokenizedHeader.size(); index++) {
            String columnName = tokenizedHeader.get(index);
            if (StringUtils.isBlank(columnName)) {
                continue;
            }

            Optional<CsvColumn> maerskCsvColumn = csvColumns.columnByName(columnName);
            if (!maerskCsvColumn.isPresent()) {
                log.warn("Column " + columnName + " could not be identified");
                continue;
            }

            columnsWithIndex.add(new CsvColumnWithIndex(maerskCsvColumn.get(), index));
        }

        return new CsvHeader(columnsWithIndex);
    }

    private Result<Void> validateNecessaryColumnsArePresent(CsvHeader csvHeader) {
        List<CsvColumn> presentColumns = csvHeader.getColumns().stream()
                .map(CsvColumnWithIndex::getCsvColumn)
                .collect(toList());

        List<CsvColumn> intersection = csvColumns.requiredColumns().stream()
                .filter(presentColumns::contains)
                .collect(toList());

        List<String> errors = new ArrayList<>();
        if (intersection.size() != csvColumns.requiredColumns().size()) {
            errors.add(REQUIRED_COLUMNS_NOT_PRESENT_ERROR);
        }

        if (presentColumns.stream().noneMatch(csvColumns.containerColumns()::contains)) {
            errors.add(MIN_ONE_CONTAINER_ERROR);
        }

        if (errors.isEmpty()) {
            return Result.success();
        } else {
            return Result.failure(errors);
        }
    }
}
