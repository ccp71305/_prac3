package com.inttra.mercury.persistence;


import com.inttra.mercury.model.country.Country;

import java.io.IOException;
import java.text.ParseException;

/**
 * ICountryDao
 *      Interface for persisting Country
 */
public interface ICountryDao {

    /**
     * Method for adding New Country
     * @param country
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country addNewCountry(Country country) throws IOException, ParseException;

    /**
     * Method for getting Country by ID
     * @param id
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country getCountryById(String id) throws IOException, ParseException;

    /**
     * Method for getting Country by Name
     * @param standardName
     * @return Country
     * @throws IOException
     * @throws ParseException
     */
    Country getCountry(String standardName) throws IOException, ParseException;
}
