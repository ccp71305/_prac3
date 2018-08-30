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
    private UnresolvedRateKey key = new UnresolvedRateKey();
    private String charge;
    private String rateBasis;
    private List<CsvContainer> containers = new ArrayList<>();
}

