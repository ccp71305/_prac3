package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import org.junit.Before;
import org.junit.Test;


public class SubdivisionDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

  private ISubdivisionDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new SubdivisionDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ISubdivisionDao.class);
  }

  @Test
  public void getSubdivision() throws Exception {
    addSubdivision();

    final Subdivision subdivision = persistenceLayer.getSubdivisionById(SAMPLE_UUID_STRING);
    final String subdivisionId = subdivision.getId();
    assertEquals(SAMPLE_UUID_STRING, subdivisionId);
  }


  @Test
  public void addSubdivision() throws Exception {
    Identifier<SubdivisionIdentifierType> id = new Identifier<>();
    id.setType(SubdivisionIdentifierType.Empty);
    id.setCreatedBy("Jeffrey Getzin");
    id.setValue("Fred");

    Subdivision participant = new Subdivision();
    participant.setId(SAMPLE_UUID_STRING);
    participant.setStandardName("Jeff Corporation");
    participant.setIdentifiers(ImmutableList.of(id));
    persistenceLayer.addNewSubdivision(participant);
  }


  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
      bind(ISubdivisionResource.class).to(SubdivisionResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
