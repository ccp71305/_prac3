package com.inttra.mercury.rates.infrastructure.fxrates;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FxRatesConfig {
    private List<FxRate> fxRateList;
}
