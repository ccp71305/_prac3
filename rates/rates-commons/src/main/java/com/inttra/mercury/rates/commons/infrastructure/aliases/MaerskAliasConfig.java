package com.inttra.mercury.rates.commons.infrastructure.aliases;

import lombok.Data;

import java.util.Map;

@Data
public class MaerskAliasConfig {
    private Map<String, Integer> companyNameToId;
    private Map<String, String> locationToUnlocCode;
    private Map<String, String> chargeCodeToDescription;
    private Map<String, String> containerCodeToInttraCode;
    private Map<String, String> moveTypeToInttraMoveType;
    private Map<String, String> rateBasisToInttraRateBasis;
    private Map<String, String> routeCodeToTradeLaneName;
}
