package com.inttra.mercury.resources;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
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
    }
  }

  private static class FakeDao implements INetworkParticipantDao {
    public NetworkParticipant getNetworkParticipantById(String id) {
      NetworkParticipant participant = new NetworkParticipant();
      participant.setStatus("My Awesome Status");
      return participant;
    }

    public int addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
      return 0;
    }

    @Override
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
            throws IOException {
      return null;
    }
  }
}