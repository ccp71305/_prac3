package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjector;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.Identifier;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.resources.INetworkParticipantResource;
import org.bson.Document;
import org.junit.*;

import java.util.UUID;

/**
 * Created by rnd001 on 1/31/2017.
 */
public class NetworkParticipantDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);

    @BeforeClass
    public static void setUp() throws Exception {

    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void getNetworkParticipant() throws Exception {
        final Injector injector = Guice.createInjector(new AppInjector());
        INetworkParticipantDao persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
        System.out.println(persistenceLayer.getNetworkParticipant(SAMPLE_UUID).getId());
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        final Injector injector = Guice.createInjector(new AppInjector());
        INetworkParticipantDao persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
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

}