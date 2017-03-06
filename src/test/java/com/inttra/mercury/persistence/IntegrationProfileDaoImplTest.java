package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import java.util.UUID;
import org.junit.Before;


public class IntegrationProfileDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private IIntegrationProfileDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new IntegrationProfileDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(IIntegrationProfileDao.class);
  }


  private static class MyModule extends AbstractModule {

    protected void configure() {
      bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
      bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
