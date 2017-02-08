package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.common.collect.ImmutableSet;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.resources.impl.LocationResource;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class LocationResourceTest {

  private static String SOME_UUID = UUID.randomUUID().toString();

  private ILocationResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(ILocationResource.class);
  }

  @Test
  public void testGetLocationById() throws Exception {
    Location participant = instance.getLocationById("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
    assertEquals("My Awesome Status", participant.getStatus());
  }

  @Test
  public void testAddNewLocation() throws Exception {
    Location fakeLocation = new Location();
    fakeLocation.setStandardName("Bob");

    Location participant = instance.addNewLocation(fakeLocation);

    assertEquals(SOME_UUID, participant.getId());
    assertEquals("Bob", participant.getStandardName());
  }

  @Test
  public void testUpdateExistingLocation() throws Exception {
    Location fakeLocation = new Location();
    fakeLocation.setId(SOME_UUID);
    fakeLocation.setStandardName("Bob");

    Location participant = instance.updateExistingLocation(fakeLocation, SOME_UUID);

    assertEquals(SOME_UUID, participant.getId());
    assertEquals("Bob", participant.getStandardName());
    assertEquals("Totally Awesome", participant.getStatus());
  }

  @Test
  public void testGetLocations() throws Exception {
    Set<Location> locations = instance.getLocations("George", null, null, null);

    assertEquals(1, locations.size());

    final Location participant = locations.iterator().next();

    assertEquals("George", participant.getStandardName());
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
      location.setId(SOME_UUID);
      return location;
    }

    @Override
    public Location updateExistingLocation(String id, Location location) throws IOException {
      location.setStatus("Totally Awesome");
      return location;
    }

    @Override
    public Location getLocationById(String id) throws IOException {
      Location location = new Location();
      location.setStatus("My Awesome Status");
      return location;
    }

    @Override
    public Set<Location> getLocations(String standardName, Integer perPage, String sort,
        String countryReference) throws IOException {
      Location location = new Location();
      location.setStandardName(standardName == null ? "Standard" : standardName);
      location.setStatus("My Awesome Status");
      return ImmutableSet.of(location);
    }
  }
}