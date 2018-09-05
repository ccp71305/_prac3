package com.inttra.mercury.rates.batch.application.parsing.maersk;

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
    public static final String MIN_ONE_CONTAINER_ERROR = "At least one container column needs to be present";

    private static final String DELIMITER = ";";

    private final CsvColumns csvColumns = new CsvColumns();

    public CsvHeader fromString(String header) {
        if (StringUtils.isBlank(header)) {
            throw new IllegalArgumentException("The header cannot be created from an empty string");
        }

        List<String> tokenizedHeader = tokenize(header);
        CsvHeader csvHeader = parseFromTokenizedHeader(tokenizedHeader);

        verifyNecessaryColumnsArePresent(csvHeader);

        return csvHeader;
    }

    private List<String> tokenize(String header) {
        return Arrays.stream(header.split(DELIMITER))
                .map(String::trim)
                .collect(toList());
    }

    private CsvHeader parseFromTokenizedHeader(List<String> tokenizedHeader) {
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

    private void verifyNecessaryColumnsArePresent(CsvHeader csvHeader) {
        List<CsvColumn> presentColumns = csvHeader.getColumns().stream()
                .map(CsvColumnWithIndex::getCsvColumn)
                .collect(toList());

        List<CsvColumn> intersection = csvColumns.requiredColumns().stream()
                .filter(presentColumns::contains)
                .collect(toList());

        if (intersection.size() != csvColumns.requiredColumns().size()) {
            throw new RuntimeException(REQUIRED_COLUMNS_NOT_PRESENT_ERROR);
        }

        if (presentColumns.stream().noneMatch(csvColumns.containerColumns()::contains)) {
            throw new RuntimeException(MIN_ONE_CONTAINER_ERROR);
        }
    }
}
