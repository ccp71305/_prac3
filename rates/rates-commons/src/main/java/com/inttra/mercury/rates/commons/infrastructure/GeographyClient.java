package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.GeographyNotFoundException;

import java.util.Optional;

public interface GeographyClient {
    Optional<Geography> getByUnlocCode(String unlocCode);
}
