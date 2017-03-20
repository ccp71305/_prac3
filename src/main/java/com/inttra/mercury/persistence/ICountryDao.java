package com.inttra.mercury.persistence;


import com.inttra.mercury.model.country.Country;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

/**
 *  Interface for persisting Country
 */
public interface ICountryDao {

    /**
     * Adding New Country
     * @param country
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country addNewCountry(Country country) throws IOException, ParseException;

    /**
     * Getting Country by ID
     * @param id
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country getCountryById(String id) throws IOException, ParseException;

    /**
     * Getting Country by Name
     * @param standardName
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country getCountry(String standardName) throws IOException, ParseException;

    /**
     * Get All the Countries
     * @return
     */
    List<Country> getAllCountries() throws IOException, ParseException;
}

