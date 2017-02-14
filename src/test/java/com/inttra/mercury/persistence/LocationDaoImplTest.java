package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.impl.LocationResource;
import org.junit.Before;

import java.util.UUID;


public class LocationDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private ILocationDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new LocationDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ILocationDao.class);
  }

// TODO: Implement this.

  private static class MyModule extends AbstractModule {

    protected void configure() {
      bind(ILocationDao.class).to(LocationDaoImpl.class);
      bind(ILocationResource.class).to(LocationResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
