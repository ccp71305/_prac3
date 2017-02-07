package com.inttra.mercury.persistence;

import com.inttra.mercury.model.location.Location;
import java.io.IOException;

/**
 *
 */
public interface ILocationDao {

  Location addNewLocation(Location location) throws IOException;

  Location updateExistingLocation(String id, Location location) throws IOException;

  Location getLocationById(String id) throws IOException;

  Location getLocation(String standardName, Integer perPage, String sort, String countryReference)
      throws IOException;
}
