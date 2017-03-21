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
     */
    Country addNewCountry(Country country) throws IOException;

    /**
     * Getting Country by ID
     * @param id
     * @return Country
     * @throws IOException
     */
    Country getCountryById(String id) throws IOException;

    /**
     * Getting Country by Name
     * @param standardName
     * @return Country
     * @throws IOException
     */
    List<Country> getCountry(String standardName) throws IOException;

}

