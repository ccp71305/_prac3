package com.inttra.mercury.rates.commons.application.aliasing;

import java.util.Optional;

public interface TradeLaneToDescriptionLookup {
    Optional<String> lookupTradeLaneDescription(String tradeLane);
}
