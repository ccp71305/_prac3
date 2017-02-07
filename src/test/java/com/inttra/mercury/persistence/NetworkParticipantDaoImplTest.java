package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantIdentifierType;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import org.junit.Before;
import org.junit.Test;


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
    Address address = new Address();
    address.setCity("Parsippany");
    address.setSubdivision("New Jersey");
    address.setCountry("United States");

    Identifier<NetworkParticipantIdentifierType> id = new Identifier<NetworkParticipantIdentifierType>();
    id.setType(NetworkParticipantIdentifierType.Empty);
    id.setCreatedBy("Jeffrey Getzin");
    id.setValue("Fred");

    NetworkParticipant participant = new NetworkParticipant();
    participant.setId(SAMPLE_UUID_STRING);
    participant.setName("Jeff Corporation");
    participant.setIdentifier(id);
    participant.setAddress(address);
    persistenceLayer.addNetworkParticipant(participant);
  }

  @Test
  public void replaceNetworkParticipant() throws Exception {
    Address address = new Address();
    address.setCity("Parsippany");
    address.setSubdivision("New Jersey");
    address.setCountry("United States");

    Identifier<NetworkParticipantIdentifierType> id = new Identifier<NetworkParticipantIdentifierType>();
    id.setType(NetworkParticipantIdentifierType.Empty);
    id.setCreatedBy("Jeffrey Getzin");
    id.setValue("Fred");

    NetworkParticipant participant = new NetworkParticipant();
    participant.setId(SAMPLE_UUID_STRING);
    participant.setName("Jeff Corporation");
    participant.setIdentifier(id);
    participant.setAddress(address);
    persistenceLayer.addNetworkParticipant(participant);

    assertEquals(participant, persistenceLayer.replaceNetworkParticipant(participant));
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
      bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}