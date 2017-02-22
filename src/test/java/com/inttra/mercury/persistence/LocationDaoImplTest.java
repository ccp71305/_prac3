package com.inttra.mercury.persistence;

import com.amazonaws.services.dynamodbv2.xspec.L;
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
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.LocationResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


public class LocationDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private ILocationDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new LocationDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ILocationDao.class);
  }


  @Test
  public void addNewLocation() throws IOException, ParseException {
    persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
            .setStandardName("Location"));
  }

  @Test
  public void getLocationById() throws IOException, ParseException {
    persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
            .setStandardName("Location"));

    Location location = (Location) persistenceLayer.getLocationById(SAMPLE_UUID_STRING);
    assertEquals(location.getStandardName(), "Location");
  }

  @Test
  public void getLocation() throws IOException, ParseException {
    persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
            .setStandardName("Location"));

    Location location = (Location) persistenceLayer.getLocation("Location", 10, "Ascending", "Country");
    assertEquals(location.getStandardName(), "Location");
  }

  private static class MyModule extends AbstractModule {

    protected void configure() {

      bind(ITransact.class).to(FakeMongoTransact.class);


      bind(ITransact.class).to(FakeMongoTransact.class);

      bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

      bind(ILocationDao.class).to(LocationDaoImpl.class);
      bind(ILocationResource.class).to(LocationResource.class);

      bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>(){}).to(new TypeLiteral<TransactWithDocument<Location>>(){});
      bind(DynamoItemBuilderFactory.class);
      bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
      bind(CountryItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
      bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
      bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    }
  }
}
