package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.country.Country;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CountryNotFoundException;

public interface CountryClient {

    Country getByCountryId(Integer countryId) throws CountryNotFoundException;
}
