package com.inttra.mercury.persistence;

import com.inttra.mercury.model.location.Location;

import java.io.IOException;
import java.util.UUID;

/**
 *
 */
public interface ILocationDao {

  Location addNewLocation(Location location) throws IOException;

  Location updateExistingLocation(UUID guid, Location location) throws IOException;

  Location getLocationByGuid(UUID guid) throws IOException;

  Location getLocation(String standardName, Integer perPage, String sort, UUID countryReference)
      throws IOException;
}
