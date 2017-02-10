package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationIdentifierType;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.impl.LocationResource;
import org.junit.Before;
import org.junit.Test;


public class LocationDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

  private ILocationDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new LocationDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ILocationDao.class);
  }

  @Test
  public void getLocation() throws Exception {
    addLocation();

    final Location location = persistenceLayer.getLocationById(SAMPLE_UUID_STRING);
    final String locationIdId = location.getId();
    assertEquals(SAMPLE_UUID_STRING, locationIdId);
  }


  @Test
  public void addLocation() throws Exception {
    Identifier<LocationIdentifierType> id = new Identifier<>();
    id.setType(LocationIdentifierType.Empty);
    id.setCreatedBy("Jeffrey Getzin");
    id.setValue("Fred");

    Location participant = new Location();
    participant.setId(SAMPLE_UUID_STRING);
    participant.setStandardName("Jeff Corporation");
    participant.setIdentifiers(ImmutableList.of(id));
    persistenceLayer.addNewLocation(participant);
  }


  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ILocationDao.class).to(LocationDaoImpl.class);
      bind(ILocationResource.class).to(LocationResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
