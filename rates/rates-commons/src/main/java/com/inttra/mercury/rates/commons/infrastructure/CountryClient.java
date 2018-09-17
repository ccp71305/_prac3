package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.infrastructure.external.countryidentifier.Country;

import java.util.Optional;

public interface CountryClient {

    Optional<Country> getByCountryId(Integer countryId);
}
