package com.inttra.mercury.resources;

import com.inttra.mercury.model.location.Location;

/**
 * Represents a web service resource that operates on Geography resource {@link Location} entity.
 */
public interface ILocationResource {

    /**
     * Adds a new {@link Location} entity
     * @param location
     * @return {@link Location}
     */
    Location addNewLocation(Location location);

    /**
     * Updates {@link Location} entity
     * @param location
     * @param id
     * @return {@link Location}
     */
    Location updateExistingLocation(Location location, String id);

    /**
     * Fetch {@link Location} entity by id
     * @param id
     * @return {@link Location}
     */
    Location getLocationById(String id);

    /**
     * Fetch {@link Location} entity for a given Standard Name
     * @param standardName
     * @param perPage
     * @param sort
     * @param countryReference
     * @return{@link Location}
     */
    Location getLocation(String standardName, Integer perPage, String sort, String countryReference);
}
