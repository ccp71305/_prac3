package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

class CsvRecordFactory {
    private static final String DELIMITER = ";";

    private final CsvHeader header;

    public CsvRecordFactory(CsvHeader header) {
        Objects.requireNonNull(header, "header");
        this.header = header;
    }

    public Result<CsvRecord> fromString(String record) {
        if (StringUtils.isBlank(record)) {
            return Result.failure("Blank record cannot be parsed to a CSV record");
        }
        String trimmedRecord = trimQuotationMarks(record);
        List<String> tokenizedRecord = tokenize(trimmedRecord);
        return parse(tokenizedRecord);
    }

    private Result<CsvRecord> parse(List<String> tokenizedRecord) {
        CsvRecord csvRecord = new CsvRecord();
        for (CsvColumnWithIndex csvColumn : header.getColumns()) {
            Result<Void> result = csvColumn.populateRecord(csvRecord, tokenizedRecord);
            if (result.isFailure()) {
                return Result.failure(result.getErrors());
            }
        }
        return Result.success(csvRecord);
    }

    private List<String> tokenize(String record) {
        return Arrays.stream(record.split(DELIMITER))
                .map(String::trim)
                .collect(toList());
    }

    private String trimQuotationMarks(String string) {
        String trimmed = string.trim();

        if (trimmed.length() > 0 && trimmed.charAt(0) == '"') {
            trimmed = trimmed.substring(1);
        }

        int length = trimmed.length();
        if (length > 0 && trimmed.charAt(length - 1) == '"') {
            trimmed = trimmed.substring(0, length - 1);
        }

        return trimmed;
    }
}
