package com.inttra.mercury.rates.api.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Commonly used charge codes
 */
@Getter
@AllArgsConstructor
public enum ChargeCodes {
    BAS("Base Ocean Freight");

    private final String description;
}
