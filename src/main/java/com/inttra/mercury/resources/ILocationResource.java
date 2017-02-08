package com.inttra.mercury.resources;

import com.inttra.mercury.model.location.Location;
import java.util.Set;

/**
 * Represents a web service resource that can fetch a {@link Location} entity.
 */
public interface ILocationResource {
  Location addNewLocation(Location location);

  Location updateExistingLocation(Location location, String id);

  Location getLocationById(String id);

  Set<Location> getLocations(String standardName, Integer perPage, String sort,
      String countryReference);
}
