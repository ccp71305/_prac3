package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class CsvRecord {
    private CsvRecordKey key = new CsvRecordKey();
    private String charge;
    private String rateBasis;
    private String currency;
    private List<CsvContainer> containers = new ArrayList<>();
}

