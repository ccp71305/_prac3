package com.inttra.mercury.persistence;


import com.inttra.mercury.model.country.Country;
import java.io.IOException;

public interface ICountryDao {

  Country addNewCountry(Country country) throws IOException;

  Country getCountryById(String id) throws IOException;

  Country getCountry(String standardName) throws IOException;
}
