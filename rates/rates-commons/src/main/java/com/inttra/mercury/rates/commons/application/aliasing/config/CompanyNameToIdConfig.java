package com.inttra.mercury.rates.commons.application.aliasing.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyNameToIdConfig {
    private Map<String, Integer> companyNameToId;
}
