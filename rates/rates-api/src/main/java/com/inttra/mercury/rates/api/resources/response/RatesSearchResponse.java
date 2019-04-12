package com.inttra.mercury.rates.api.resources.response;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@ApiModel(value = "Response", description = "Response object with list of rates")
public class RatesSearchResponse {
    private List<CanonicalRate> rates;
}
