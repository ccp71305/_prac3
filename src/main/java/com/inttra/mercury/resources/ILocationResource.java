package com.inttra.mercury.resources;

import com.inttra.mercury.model.location.Location;

import java.util.UUID;

/**
 * Represents a web service resource that can fetch a {@link Location} entity.
 */
public interface ILocationResource {
  Location addNewLocation(Location location);

  Location updateExistingLocation(Location location, UUID guid);

  Location getLocationByGuid(UUID guid);

  Location getLocation(String standardName, Integer perPage, String sort,
      UUID countryReference);
}
