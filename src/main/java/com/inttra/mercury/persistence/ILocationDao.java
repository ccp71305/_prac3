package com.inttra.mercury.persistence;

import com.inttra.mercury.model.location.Location;
import java.io.IOException;
import java.util.Set;

/**
 *
 */
public interface ILocationDao {

  Location addNewLocation(Location location) throws IOException;

  Location updateExistingLocation(String id, Location location) throws IOException;

  Location getLocationById(String id) throws IOException;

  Set<Location> getLocations(String standardName, Integer perPage, String sort,
      String countryReference) throws IOException;
}
