package com.inttra.mercury.rates.commons.application.aliasing.config;

import lombok.Data;

import java.util.Map;

@Data
public class UnlocCodeToAliasConfig {
    private Map<String, String> unlocCodeToAlias;
}
