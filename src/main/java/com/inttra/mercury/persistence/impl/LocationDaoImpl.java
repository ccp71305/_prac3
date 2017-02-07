package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import java.io.IOException;
import javax.annotation.Nullable;


@Singleton
public class LocationDaoImpl implements ILocationDao {

  private ITransact transact = null;

  @Inject
  public LocationDaoImpl(ITransact transact) {
    this.transact = transact;
  }

  @Override
  public Location addNewLocation(Location location) throws IOException {
    return null; // TODO: Implement this
  }

  @Override
  public Location updateExistingLocation(String id, Location location) throws IOException {
    return null; // TODO: Implement this
  }

  @Override
  public Location getLocationById(String id) throws IOException {
    return null; // TODO: Implement this
  }

  @Override
  public Location getLocation(
      @Nullable String standardName,
      @Nullable Integer perPage,
      @Nullable String sort,
      @Nullable String countryReference) throws IOException {
    return null; // TODO: Implement this
  }
}