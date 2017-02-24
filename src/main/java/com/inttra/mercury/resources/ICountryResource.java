package com.inttra.mercury.resources;

import com.inttra.mercury.model.country.Country;

/**
 * Represents a web service resource that operates on Geography resource {@link Country} entity.
 */
public interface ICountryResource {

    /**
     * Method for adding new {@link Country} entity.
     *      Key Elements (Country POJO)
     *          Id, Standard Name, Latitude, Longitude
     * @param country
     * @return {@link Country}
     */
    Country addNewCountry(Country country);

    /**
     * Method to get {@link Country} entity by ID
     * @param id
     * @return {@link Country}
     */
    Country getCountryById(String id);

    /**
     * Method to Get {@link Country} entity using Standard Name
     * @param standardName
     * @return {@link Country}
     */
    Country getCountry(String standardName);
}
