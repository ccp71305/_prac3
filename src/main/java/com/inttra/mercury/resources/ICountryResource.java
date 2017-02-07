package com.inttra.mercury.resources;

import com.inttra.mercury.model.country.Country;

public interface ICountryResource {
  public Country addNewCountry(Country country);

  public Country getCountryById(String id);

  public Country getCountry(String standardName);
}
