package com.inttra.mercury.rates.commons.application.aliasing;

import java.util.Optional;

public interface ChargeCodeToDescriptionLookup {
    Optional<String> lookupChargeCodeDescription(String chargeCode);
}
