package com.inttra.mercury.rates.commons.application.aliasing.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChargeCodeDescriptionConfig {
    private Map<String, String> chargeCodeToDescription;
}
