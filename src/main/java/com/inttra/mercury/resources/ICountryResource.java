package com.inttra.mercury.resources;

import com.inttra.mercury.model.country.Country;

import java.util.UUID;

public interface ICountryResource {
  public Country addNewCountry(Country country);

  public Country getCountryByGuid(UUID guid);

  public Country getCountry(String standardName);
}
