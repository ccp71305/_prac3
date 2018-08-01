package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.infrastructure.external.Geography;

import java.util.Optional;

public interface GeographyClient {
    Optional<Geography> getByUnlocCode(String unlocCode);
}
