package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.dynamodb.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.TransactWithDocument;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


public class SubdivisionDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private ISubdivisionDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new SubdivisionDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ISubdivisionDao.class);
  }

  @Test
  public void addNewSubdivision() throws IOException, ParseException {
    persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
            .setStandardName("Subdivision"));
  }

  @Test
  public void getSubdivisionById() throws IOException, ParseException {
    persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
            .setStandardName("Subdivision"));

    Subdivision subdivision = (Subdivision) persistenceLayer.getSubdivisionById(SAMPLE_UUID_STRING);
    assertEquals(subdivision.getStandardName(), "Subdivision");
  }

  @Test
  public void getSubdivision() throws IOException, ParseException {
    persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
            .setStandardName("Subdivision"));

    Subdivision subdivision = (Subdivision) persistenceLayer.getSubdivision("Subdivision");
    assertEquals(subdivision.getStandardName(), "Subdivision");
  }

  private static class MyModule extends AbstractModule {

    protected void configure() {


      bind(ITransact.class).to(FakeMongoTransact.class);

      bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

      bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
      bind(ISubdivisionResource.class).to(SubdivisionResource.class);

      bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>(){}).to(new TypeLiteral<TransactWithDocument<Subdivision>>(){});
      bind(DynamoItemBuilderFactory.class);
      bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
      bind(CountryItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
      bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
      bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    }
  }
}
