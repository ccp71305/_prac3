package com.inttra.mercury.rates.api.resources.response;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AddonsSearchResponse {
    private List<CanonicalAddon> addons;
}
