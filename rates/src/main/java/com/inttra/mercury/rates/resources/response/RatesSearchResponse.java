package com.inttra.mercury.rates.resources.response;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RatesSearchResponse {
    private List<CanonicalRate> rates;
}
