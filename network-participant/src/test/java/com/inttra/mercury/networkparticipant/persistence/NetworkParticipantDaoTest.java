package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


/**
 * NetworkParticipantDaoTest - Test class for Network Participant Persistence via NetworkParticipantDao
 */
@Category(IntegrationTest.class)
public class NetworkParticipantDaoTest {

    private static NetworkParticipantDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(NetworkParticipantMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(NetworkParticipantDao.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant1 = addNetworkParticipant();

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(networkParticipant1.getId());
        final int networkParticipantId = networkParticipant.getId();
        assertEquals(networkParticipant1.getId(), networkParticipantId);
    }

    @Test
    public void getAllNetworkParticipants() throws Exception {
        NetworkParticipant networkParticipant1 = addNetworkParticipant();

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(networkParticipant1.getId());
        final int networkParticipantId = networkParticipant.getId();
        assertEquals(networkParticipant1.getId(), networkParticipantId);
    }


    @Test
    public void addNetworkParticipantTest() throws Exception {
        addNetworkParticipant();
    }

    private NetworkParticipant addNetworkParticipant() throws IOException, ParseException {
        NetworkParticipant participant = buildNetworkParticipant();
        assertTrue(persistenceLayer.addNetworkParticipant(participant).getId() != 0);
        return participant;
    }

    @Test
    public void deleteNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant();
        assertTrue(persistenceLayer.deleteNetworkParticipant(networkParticipant.getId()) != 0);
    }

    @Test
    public void updateNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant();

        networkParticipant.setName("Sample Update");
        NetworkParticipant networkParticipant1 = persistenceLayer.upsertNetworkParticipant(networkParticipant);
        assertEquals("Sample Update" , networkParticipant1.getName());
    }

    private NetworkParticipant buildNetworkParticipant() {
        Address address = Address.builder().id(1).city("Parsippany").subdivision("New Jersey").country("United States").build();

        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.Sample);
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Admin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        NetworkParticipant participant = NetworkParticipant.builder().name("Sample Corporation").identifier(identifiers).address(addresses).build();
        return participant;
    }

}