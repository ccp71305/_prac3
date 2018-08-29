package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.EqualsAndHashCode;
import lombok.Value;

import java.util.function.BiConsumer;

@Value
@EqualsAndHashCode(exclude = "recordSetter")
class CsvColumn {
    private final String columnName;
    private final BiConsumer<CsvRecord, String> recordSetter;
}