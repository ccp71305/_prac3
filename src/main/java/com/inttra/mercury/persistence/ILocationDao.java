package com.inttra.mercury.persistence;

import com.inttra.mercury.model.location.Location;

import java.io.IOException;
import java.text.ParseException;

/**
 *
 */
public interface ILocationDao {

  Location addNewLocation(Location location) throws IOException, ParseException;

  Location updateExistingLocation(String id, Location location) throws IOException;

  Location getLocationById(String id) throws IOException, ParseException;

  Location getLocation(String standardName, Integer perPage, String sort, String countryReference)
      throws IOException, ParseException;
}
