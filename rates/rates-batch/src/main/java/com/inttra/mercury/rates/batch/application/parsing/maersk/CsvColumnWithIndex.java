package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
class CsvColumnWithIndex {
    public static final String NO_HEADER_CORRELATION_ERROR = "Header columns do not correlate with record";

    private CsvColumn csvColumn;
    private int columnIndex;

    Result<Void> populateRecord(CsvRecord record, List<String> tokenizedRecord) {
        if (columnIndex >= tokenizedRecord.size()) {
            return Result.failure(NO_HEADER_CORRELATION_ERROR);
        }
        csvColumn.getRecordSetter().accept(record, tokenizedRecord.get(columnIndex));
        return Result.success();
    }
}
