package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.UUID;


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
  public Location updateExistingLocation(UUID guid, Location location) throws IOException {
    return null; // TODO: Implement this
  }

  @Override
  public Location getLocationByGuid(UUID guid) throws IOException {
    return null; // TODO: Implement this
  }

  @Override
  public Location getLocation(
      @Nullable String standardName,
      @Nullable Integer perPage,
      @Nullable String sort,
      @Nullable UUID countryReference) throws IOException {
    return null; // TODO: Implement this
  }
}