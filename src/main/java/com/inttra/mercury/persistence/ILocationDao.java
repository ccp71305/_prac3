package com.inttra.mercury.persistence;

import com.inttra.mercury.model.location.Location;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

/**
 * Interface for persisting Location Object
 */
public interface ILocationDao {

    /**
     * Adding new Location
     * @param location
     * @return Location
     * @throws IOException
     * @throws ParseException
     */
    Location addNewLocation(Location location) throws IOException, ParseException;

    /**
     * Updating existing Location
     * @param id
     * @param location
     * @return Location
     * @throws IOException
     */
    Location updateExistingLocation(String id, Location location) throws IOException;

    /**
     * Getting Location by Id
     * @param id
     * @return Location
     * @throws IOException
     * @throws ParseException
     */
    Location getLocationById(String id) throws IOException, ParseException;

    /**
     * Getting Set of Locations by Name
     * @param standardName
     * @param perPage
     * @param sort
     * @param countryReference
     * @return Location
     * @throws IOException
     * @throws ParseException
     */
    List<Location> getLocation(String standardName, Integer perPage, String sort, String countryReference)
            throws IOException, ParseException;
}
