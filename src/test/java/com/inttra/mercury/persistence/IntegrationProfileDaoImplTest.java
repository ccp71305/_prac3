package com.inttra.mercury.persistence;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.integrationprofile.Address;
import com.inttra.mercury.model.integrationprofile.Identifier;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.IntegrationProfileResource;
import org.junit.*;

import java.util.UUID;


public class IntegrationProfileDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private IIntegrationProfileDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new IntegrationProfileDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(IIntegrationProfileDao.class);
  }

  @Test
  public void getNetworkParticipant() throws Exception {
    addNetworkParticipant();
    final IntegrationProfile networkParticipant = persistenceLayer
        .getNetworkParticipant(SAMPLE_UUID);
    final UUID networkParticipantId = networkParticipant.getId();
    assertEquals(SAMPLE_UUID, networkParticipantId);
  }

  @Test
  public void addNetworkParticipant() throws Exception {
    persistenceLayer.addNetworkParticipant(
        new IntegrationProfile.Builder()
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

  private static class MyModule extends AbstractModule {

    protected void configure() {
      bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
      bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
      bind(ITransact.class).to(FakeMongoTransact.class);
    }
  }
}
