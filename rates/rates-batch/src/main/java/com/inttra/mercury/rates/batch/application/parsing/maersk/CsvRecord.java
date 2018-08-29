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
    @Builder.Default
    private UnresolvedRateKey key = new UnresolvedRateKey();
    private String charge;
    private String rateBasis;
    @Builder.Default
    private List<CsvContainer> containers = new ArrayList<>();
}

