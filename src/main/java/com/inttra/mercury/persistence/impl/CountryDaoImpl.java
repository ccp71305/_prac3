package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import java.io.IOException;

public class CountryDaoImpl extends AbstractDao<Country> implements ICountryDao {
  private static final String MONGODB_Collection = "Country";

  @Inject
  public CountryDaoImpl(ITransact transact) {
    super(transact);
  }

  @Override
  String getCollection() {
    return MONGODB_Collection;
  }

  /**
   *
   * @param id
   *
   * @return
   */
  public Country getCountryById(final String id) throws IOException {
    return getItemById(id, Country.class);
  }

  public Country addNewCountry(Country country) throws IOException {
    return addNewItem(country);
  }

  @Override
  public Country getCountry(String standardName) throws IOException {
    return null; // TODO: Implement this.
  }
}
