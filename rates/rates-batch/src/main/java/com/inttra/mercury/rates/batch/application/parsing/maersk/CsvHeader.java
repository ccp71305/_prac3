package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
class CsvHeader {
    private List<CsvColumnWithIndex> columns;
}
