package com.inttra.mercury.persistence;


import com.inttra.mercury.model.country.Country;

import java.io.IOException;
import java.util.UUID;

public interface ICountryDao {

  Country addNewCountry(Country country) throws IOException;

  Country getCountryByGuid(UUID guid) throws IOException;

  Country getCountry(String standardName) throws IOException;
}
