package com.inttra.mercury.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.country.Country;

import javax.ws.rs.GET;
import java.util.List;

/**
 * Represents a web service resource that operates on Geography resource {@link Country} entity.
 */
public interface ICountryResource {

    /**
     * Adding new {@link Country} entity.
     *      Key Elements (Country POJO)
     *          Id, Standard Name, Latitude, Longitude
     * @param country
     * @return {@link Country}
     */
    Country addNewCountry(Country country);

    /**
     * Get {@link Country} entity by ID
     * @param id
     * @return {@link Country}
     */
    Country getCountryById(String id);

    /**
     * Get {@link Country} entity using Standard Name
     * Get All Countries if Standard Name is not provided
     * @param standardName
     * @return {@link Country}
     */
    List<Country> getCountry(String standardName);

}
