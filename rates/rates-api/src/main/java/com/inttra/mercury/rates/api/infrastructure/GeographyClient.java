package com.inttra.mercury.rates.api.infrastructure;

import com.inttra.mercury.rates.api.infrastructure.external.Geography;

import java.util.Optional;

public interface GeographyClient {
    Optional<Geography> getByUnlocCode(String unlocCode);
}
