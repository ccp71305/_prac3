package com.inttra.atlantida.network.country;

public interface CountryClient {

    Country getByCountryId(Integer countryId) throws CountryNotFoundException;
}
