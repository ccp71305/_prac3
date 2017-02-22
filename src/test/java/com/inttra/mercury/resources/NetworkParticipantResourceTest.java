package com.inttra.mercury.resources;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.TransactWithDocument;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class NetworkParticipantResourceTest {

  private INetworkParticipantResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(INetworkParticipantResource.class);
  }

  @Test
  public void testGetNetworkParticipant() throws Exception {
    NetworkParticipant participant = instance
            .getNetworkParticipant("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
    assertEquals("My Awesome Status", participant.getStatus());
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
      bind(INetworkParticipantDao.class).to(FakeDao.class);

      bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

      bind(new TypeLiteral<ITransact<Location>>(){}).to(new TypeLiteral<TransactWithDocument<Location>>(){});
      bind(DynamoItemBuilderFactory.class);
      bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
      bind(CountryItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
      bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
      bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    }
  }

  private static class FakeDao implements INetworkParticipantDao {
    public NetworkParticipant getNetworkParticipantById(String id) {
      NetworkParticipant participant = new NetworkParticipant();
      participant.setStatus("My Awesome Status");
      return participant;
    }

    public void addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
    }

    @Override
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
            throws IOException {
      return null;
    }
  }
}