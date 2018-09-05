package com.inttra.mercury.rates.api.resources.response;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RatesSearchResponse {
    private List<CanonicalRate> rates;
}
