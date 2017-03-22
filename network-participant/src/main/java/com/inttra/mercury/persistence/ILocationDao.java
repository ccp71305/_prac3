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
     */
    Location addNewLocation(Location location) throws IOException;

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
     */
    Location getLocationById(String id) throws IOException;

    /**
     * Getting Set of Locations by Name
     * @param standardName
     * @param countryReference
     * @param subdivisionReference
     * @param perPage
     * @param sort
     * @return Location
     * @throws IOException
     */
    List<Location> getLocation(String standardName, String countryReference, String subdivisionReference, Integer perPage, String sort)
            throws IOException;
}
