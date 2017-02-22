package com.inttra.mercury.resources;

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
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.impl.LocationResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class LocationResourceTest {

  private ILocationResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(ILocationResource.class);
  }

  @Test
  public void testGetLocationByGuid() throws Exception {
    Location participant = instance
        .getLocationById("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
//    assertEquals("My Awesome Status", participant.getStatus());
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

  private static class FakeDao implements ILocationDao {
    @Override
    public Location addNewLocation(Location location) throws IOException {
      return null;
    }

    @Override
    public Location updateExistingLocation(String id, Location location) throws IOException {
      return null;
    }

    @Override
    public Location getLocationById(String id) throws IOException {
      return null;
    }

    @Override
    public Location getLocation(String standardName, Integer perPage, String sort,
        String countryReference) throws IOException {
      return null;
    }
  }
}