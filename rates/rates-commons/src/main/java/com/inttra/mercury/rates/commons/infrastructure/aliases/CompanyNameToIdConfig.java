package com.inttra.mercury.rates.commons.infrastructure.aliases;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class CompanyNameToIdConfig {
    private Map<String, Integer> maerskCompanyNameToId;
    private Map<String, Integer> evergreenCompanyNameToId;
}
