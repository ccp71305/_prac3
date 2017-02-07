package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.Identifier;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant.Builder;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;


public class NetworkParticipantDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);

  private INetworkParticipantDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new NetworkParticipantDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
  }

  @Test
  public void getNetworkParticipant() throws Exception {
    addNetworkParticipant();

    final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipant(SAMPLE_UUID);
    final UUID networkParticipantId = networkParticipant.getId();
    assertEquals(SAMPLE_UUID, networkParticipantId);
  }


  @Test
  public void addNetworkParticipant() throws Exception {
    persistenceLayer.addNetworkParticipant(
        new NetworkParticipant.Builder()
            .setId(SAMPLE_UUID)
            .setName("Jeff Corporation")
            .setIdentifier(new Identifier.Builder()
                .setType("A")
                .setCreatedBy("Jeffrey Getzin")
                .setValue("Fred")
                .build())
            .setAddress(new Address.Builder()
                .setCity("Parsippany")
                .setSubdivision("New Jersey")
                .setCountry("United States")
                .build())
            .build());
  }

  @Test
  public void replaceNetworkParticipant() throws Exception {
    NetworkParticipant participant = new Builder()
        .setId(SAMPLE_UUID)
        .setName("Jeff Corporation")
        .setIdentifier(new Identifier.Builder()
            .setType("A")
            .setCreatedBy("Jeffrey Getzin")
            .setValue("Fred")
            .build())
        .setAddress(new Address.Builder()
            .setCity("Parsippany")
            .setSubdivision("New Jersey")
            .setCountry("United States")
            .build())
        .build();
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