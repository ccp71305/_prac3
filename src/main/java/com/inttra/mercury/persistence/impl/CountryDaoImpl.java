package com.inttra.mercury.persistence.impl;

import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;

import java.io.IOException;
import java.util.UUID;

public class CountryDaoImpl implements ICountryDao {

  @Override
  public Country addNewCountry(Country country) throws IOException {
    return null; // TODO: Implement this.
  }

  @Override
  public Country getCountryByGuid(UUID guid) throws IOException {
    return null; // TODO: Implement this.
  }

  @Override
  public Country getCountry(String standardName) throws IOException {
    return null; // TODO: Implement this.
  }
}
