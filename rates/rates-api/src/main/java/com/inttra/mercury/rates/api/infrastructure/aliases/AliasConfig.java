package com.inttra.mercury.rates.api.infrastructure.aliases;

import lombok.Data;

import java.util.Map;

@Data
public class AliasConfig {
    private Map<String, Integer> companyNameToId;
    private Map<String, String> locationToUnlocCode;
    private Map<String, String> chargeCodeToDescription;
    private Map<String, String> containerCodeToInttraCode;
}
