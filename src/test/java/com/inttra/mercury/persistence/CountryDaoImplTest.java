package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import com.inttra.mercury.resources.impl.CountryResource;
import org.junit.Before;
import org.junit.Test;


public class CountryDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

  private ICountryDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new CountryDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ICountryDao.class);
  }

  @Test
  public void getCountry() throws Exception {
    addCountry();

    final Country country = persistenceLayer.getCountryById(SAMPLE_UUID_STRING);
    final String countryId = country.getId();
    assertEquals(SAMPLE_UUID_STRING, countryId);
  }


  @Test
  public void addCountry() throws Exception {
    Identifier<CountryIdentifierType> id = new Identifier<>();
    id.setType(CountryIdentifierType.Empty);
    id.setCreatedBy("Jeffrey Getzin");
    id.setValue("Fred");

    Country participant = new Country();
    participant.setId(SAMPLE_UUID_STRING);
    participant.setStandardName("Jeff Corporation");
    participant.setIdentifiers(ImmutableList.of(id));
    persistenceLayer.addNewCountry(participant);
  }


  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ICountryDao.class).to(CountryDaoImpl.class);
      bind(ICountryResource.class).to(CountryResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}