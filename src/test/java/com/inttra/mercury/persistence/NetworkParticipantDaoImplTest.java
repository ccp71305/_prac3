package com.inttra.mercury.persistence;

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
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantIdentifierType;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;


public class NetworkParticipantDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

  private INetworkParticipantDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new NetworkParticipantDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
  }

  @Test
  public void getNetworkParticipant() throws Exception {
    addNetworkParticipant();

    final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(SAMPLE_UUID_STRING);
    final String networkParticipantId = networkParticipant.getId();
    assertEquals(SAMPLE_UUID_STRING, networkParticipantId);
  }


  @Test
  public void addNetworkParticipant() throws Exception {
    persistenceLayer.addNetworkParticipant(
        new NetworkParticipant()
            .setId(SAMPLE_UUID_STRING)
            .setName("Jeff Corporation")
            .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                .setType(NetworkParticipantIdentifierType.Empty)
                .setCreatedBy("Jeffrey Getzin")
                .setValue("Fred"))
            .setAddress(new Address()
                .setCity("Parsippany")
                .setSubdivision("New Jersey")
                .setCountry("United States")));
  }

  @Test
  public void replaceNetworkParticipant() throws Exception {
    NetworkParticipant participant = new NetworkParticipant()
        .setId(SAMPLE_UUID_STRING)
        .setName("Jeff Corporation")
        .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
            .setType(NetworkParticipantIdentifierType.Empty)
            .setCreatedBy("Jeffrey Getzin")
            .setValue("Fred"))
        .setAddress(new Address()
            .setCity("Parsippany")
            .setSubdivision("New Jersey")
            .setCountry("United States"));
    assertEquals(participant, persistenceLayer.replaceNetworkParticipant(participant));
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

      bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
//      bind(ITransact.class).to(TransactWithMapper.class);
      bind(new TypeLiteral<ITransact<NetworkParticipant>>(){}).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>(){});
      bind(DynamoItemBuilderFactory.class);
      bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
      bind(CountryItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
      bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
      bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    }
  }
}