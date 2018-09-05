package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.EqualsAndHashCode;
import lombok.Value;

import java.util.List;

@Value
@EqualsAndHashCode
class CsvColumnWithIndex {
    public static final String NO_HEADER_CORRELATION_ERROR = "Header columns do not correlate with record";

    private final CsvColumn csvColumn;
    private final int columnIndex;

    public void populateRecord(CsvRecord record, List<String> tokenizedRecord) {
        if (columnIndex >= tokenizedRecord.size()) {
            throw new RuntimeException(NO_HEADER_CORRELATION_ERROR);
        }
        csvColumn.getRecordSetter().accept(record, tokenizedRecord.get(columnIndex));
    }
}
