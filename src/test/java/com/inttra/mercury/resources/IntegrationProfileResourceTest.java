package com.inttra.mercury.resources;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;

import java.io.IOException;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class IntegrationProfileResourceTest {

  private IIntegrationProfileResource instance;

  @Before
  public void setUp() throws Exception {
    Injector injector = Guice.createInjector(new MyModule());
    instance = injector.getInstance(IIntegrationProfileResource.class);
  }

  @Test
  public void testGetNetworkParticipant() throws Exception {
    IntegrationProfile participant = instance
        .getNetworkParticipant("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
    assertEquals("My Awesome Status", participant.getStatus());
  }

  private static class MyModule extends AbstractModule {
    protected void configure() {
      bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
      bind(IIntegrationProfileDao.class).to(FakeDao.class);
    }
  }

  private static class FakeDao implements IIntegrationProfileDao {
    public IntegrationProfile getNetworkParticipant(UUID guid) {
      return new IntegrationProfile.Builder()
          .setStatus("My Awesome Status")
          .build();
    }

    public int addNetworkParticipant(IntegrationProfile networkParticipant) throws IOException {
      return 0;
    }
  }
}