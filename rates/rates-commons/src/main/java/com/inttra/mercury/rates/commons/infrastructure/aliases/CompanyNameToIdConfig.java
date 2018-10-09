package com.inttra.mercury.rates.commons.infrastructure.aliases;

import lombok.Data;

import java.util.Map;

@Data
public class CompanyNameToIdConfig {
    private Map<String, Integer> companyNameToId;
}
