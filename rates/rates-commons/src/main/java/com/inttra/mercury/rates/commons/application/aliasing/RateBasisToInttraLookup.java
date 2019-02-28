package com.inttra.mercury.rates.commons.application.aliasing;

import java.util.Optional;

public interface RateBasisToInttraLookup {
    Optional<String> lookupInttraRateBasis(String rateBasis);
}
