package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import java.io.IOException;
import java.util.Set;


@Singleton
public class LocationDaoImpl extends AbstractDao<Location> implements ILocationDao {
  private static final String MONGODB_Collection = "Location";

  @Inject
  public LocationDaoImpl(ITransact transact) {
    super(transact);
  }

  @Override
  String getCollection() {
    return MONGODB_Collection;
  }

  /**
   *
   * @param id
   *
   * @return
   */
  public Location getLocationById(final String id) throws IOException {
    return getItemById(id, Location.class);
  }

  @Override
  public Set<Location> getLocations(String standardName, Integer perPage, String sort,
      String countryReference) throws IOException {
    return null; // TODO: Implement this.
  }

  public Location addNewLocation(Location location) throws IOException {
    return addNewItem(location);
  }

  @Override
  public Location updateExistingLocation(String id, Location location) throws IOException {
    return null; // TODO: Implement thos.
  }
}