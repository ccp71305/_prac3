package com.inttra.mercury.persistence;


import com.inttra.mercury.model.country.Country;

import java.io.IOException;
import java.text.ParseException;

public interface ICountryDao {

  Country addNewCountry(Country country) throws IOException, ParseException;

  Country getCountryById(String id) throws IOException, ParseException;

  Country getCountry(String standardName) throws IOException, ParseException;
}
