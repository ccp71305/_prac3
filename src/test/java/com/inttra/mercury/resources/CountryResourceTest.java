package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.resources.impl.CountryResource;
import java.io.IOException;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class CountryResourceTest {

  private static String SOME_UUID = UUID.randomUUID().toString();

  private ICountryResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(ICountryResource.class);
  }

  @Test
  public void testGetLocationById() throws Exception {
    Country country = instance.getCountryById("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
    assertEquals("My Awesome Status", country.getStatus());
  }

  @Test
  public void testAddNewLocation() throws Exception {
    Country fakeCountry = new Country();
    fakeCountry.setStandardName("Bob");

    Country participant = instance.addNewCountry(fakeCountry);

    assertEquals(SOME_UUID, participant.getId());
    assertEquals("Bob", participant.getStandardName());
  }

  @Test
  public void testGetLocations() throws Exception {
    Country country = instance.getCountry("George");

    assertEquals("George", country.getStandardName());
    assertEquals("My Awesome Status", country.getStatus());
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ICountryResource.class).to(CountryResource.class);
      bind(ICountryDao.class).to(FakeDao.class);
    }
  }

  private static class FakeDao implements ICountryDao {
    @Override
    public Country addNewCountry(Country country) throws IOException {
      country.setId(SOME_UUID);
      return country;
    }

    @Override
    public Country getCountryById(String id) throws IOException {
      Country country = new Country();
      country.setStatus("My Awesome Status");
      return country;
    }

    @Override
    public Country getCountry(String standardName) throws IOException {
      Country country = new Country();
      country.setStandardName(standardName == null ? "Standard" : standardName);
      country.setStatus("My Awesome Status");
      return country;
    }
  }
}