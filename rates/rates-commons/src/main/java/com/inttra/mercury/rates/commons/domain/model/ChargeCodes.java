package com.inttra.mercury.rates.commons.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * Commonly used charge codes
 */
@Getter
@AllArgsConstructor
public enum ChargeCodes {
    BAS("BAS", "Base Ocean Freight"),
    OF("O.F.", "Ocean Freight");

    public static boolean isBaseCharge(String chargeCode) {
        return BAS.chargeCode.equals(chargeCode) || OF.chargeCode.equals(chargeCode);
    }

    private final String chargeCode;
    private final String description;
}
