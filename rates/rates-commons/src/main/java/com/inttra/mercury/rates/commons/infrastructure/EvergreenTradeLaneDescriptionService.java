package com.inttra.mercury.rates.commons.infrastructure;

import java.util.Optional;

public interface EvergreenTradeLaneDescriptionService {
    Optional<String> getTradeLaneDescription(String tradeLane);
}
