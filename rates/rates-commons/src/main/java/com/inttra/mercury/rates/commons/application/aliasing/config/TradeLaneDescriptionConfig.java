package com.inttra.mercury.rates.commons.application.aliasing.config;

import lombok.Data;

import java.util.Map;

@Data
public class TradeLaneDescriptionConfig {
    private Map<String, String> tradeLaneToDescription;
}
