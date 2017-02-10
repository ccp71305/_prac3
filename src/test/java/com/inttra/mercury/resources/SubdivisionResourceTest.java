package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import java.io.IOException;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class SubdivisionResourceTest {

  private static String SOME_UUID = UUID.randomUUID().toString();

  private ISubdivisionResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(ISubdivisionResource.class);
  }

  @Test
  public void testGetLocationById() throws Exception {
    Subdivision subdivision = instance.getSubdivisionById("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
    assertEquals("My Awesome Status", subdivision.getStatus());
  }

  @Test
  public void testAddNewLocation() throws Exception {
    Subdivision fakeSubdivision = new Subdivision();
    fakeSubdivision.setStandardName("Bob");

    Subdivision participant = instance.addNewSubdivision(fakeSubdivision);

    assertEquals(SOME_UUID, participant.getId());
    assertEquals("Bob", participant.getStandardName());
  }

  @Test
  public void testGetLocations() throws Exception {
    Subdivision subdivision = instance.getSubdivision("George");

    assertEquals("George", subdivision.getStandardName());
    assertEquals("My Awesome Status", subdivision.getStatus());
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ISubdivisionResource.class).to(SubdivisionResource.class);
      bind(ISubdivisionDao.class).to(FakeDao.class);
    }
  }

  private static class FakeDao implements ISubdivisionDao {
    @Override
    public Subdivision addNewSubdivision(Subdivision subdivision) throws IOException {
      subdivision.setId(SOME_UUID);
      return subdivision;
    }

    @Override
    public Subdivision getSubdivisionById(String id) throws IOException {
      Subdivision subdivision = new Subdivision();
      subdivision.setStatus("My Awesome Status");
      return subdivision;
    }

    @Override
    public Subdivision getSubdivision(String standardName) throws IOException {
      Subdivision subdivision = new Subdivision();
      subdivision.setStandardName(standardName == null ? "Standard" : standardName);
      subdivision.setStatus("My Awesome Status");
      return subdivision;
    }
  }
}