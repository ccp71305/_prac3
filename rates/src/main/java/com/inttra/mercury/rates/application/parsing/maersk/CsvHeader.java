package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.Value;

import java.util.List;

@Value
class CsvHeader {
    private final List<CsvColumnWithIndex> columns;
}
