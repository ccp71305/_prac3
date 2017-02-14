package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import com.inttra.mercury.resources.impl.CountryResource;
import org.junit.Before;

import java.util.UUID;


public class CountryDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private ICountryDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new CountryDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ICountryDao.class);
  }

// TODO: Implement this.

  private static class MyModule extends AbstractModule {

    protected void configure() {
      bind(ICountryDao.class).to(CountryDaoImpl.class);
      bind(ICountryResource.class).to(CountryResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
