package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;

import com.inttra.mercury.resources.impl.LocationResource;
import java.io.IOException;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class LocationResourceTest {

  private ILocationResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(ILocationResource.class);
  }

  @Test
  public void testGetLocationByGuid() throws Exception {
    Location participant = instance
        .getLocationByGuid(UUID.fromString("7a6786a9-3e83-4c60-84f9-3ea0b234a15c"));
    assertEquals("My Awesome Status", participant.getStatus());
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ILocationResource.class).to(LocationResource.class);
      bind(ILocationDao.class).to(FakeDao.class);
    }
  }

  private static class FakeDao implements ILocationDao {
    @Override
    public Location addNewLocation(Location location) throws IOException {
      return null;
    }

    @Override
    public Location updateExistingLocation(UUID guid, Location location) throws IOException {
      return null;
    }

    @Override
    public Location getLocationByGuid(UUID guid) throws IOException {
      return (Location) new Location().setStatus("My Awesome Status");
    }

    @Override
    public Location getLocation(String standardName, Integer perPage, String sort,
        UUID countryReference) throws IOException {
      return null;
    }
  }
}