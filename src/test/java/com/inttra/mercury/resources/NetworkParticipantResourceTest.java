package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import com.inttra.mercury.model.networkparticipant.impl.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class NetworkParticipantResourceTest {

  private INetworkParticipantResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(INetworkParticipantResource.class);
  }

  @Test
  public void testGetNetworkParticipant() throws Exception {
    INetworkParticipant participant = instance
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
    public INetworkParticipant getNetworkParticipant(UUID guid) {
      return new NetworkParticipant.Builder()
          .setStatus("My Awesome Status")
          .build();
    }
  }
}