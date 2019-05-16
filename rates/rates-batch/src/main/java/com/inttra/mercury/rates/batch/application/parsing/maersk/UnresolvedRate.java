package com.inttra.mercury.rates.batch.application.parsing.maersk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnresolvedRate {
    private UnresolvedRateKey key;
    private List<CsvCharge> charges;
}
