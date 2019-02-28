package com.inttra.mercury.rates.commons.application.aliasing.config;

import lombok.Data;

import java.util.Map;

@Data
public class ChargeCodeDescriptionConfig {
    private Map<String, String> chargeCodeToDescription;
}
