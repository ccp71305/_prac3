package com.inttra.mercury.rates.commons.application.aliasing;

import java.util.Optional;

public interface ContainerCodeToInttraLookup {
    Optional<String> lookupInttraChargeCode(String containerCode);
}
