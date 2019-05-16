package com.inttra.mercury.rates.api.resources.response;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddonsSearchResponse {
    private List<CanonicalAddon> addons;
}
