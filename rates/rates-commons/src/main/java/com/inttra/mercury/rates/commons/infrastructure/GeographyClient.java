package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.GeographyNotFoundException;

public interface GeographyClient {

    Geography getByUnlocCode(String unlocCode) throws GeographyNotFoundException;
}
