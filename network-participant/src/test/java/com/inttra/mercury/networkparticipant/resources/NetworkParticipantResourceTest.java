package com.inttra.mercury.networkparticipant.resources;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class NetworkParticipantResourceTest {

    private static NetworkParticipantResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(NetworkParticipantMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(NetworkParticipantResource.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant("Get Test"));

        List<NetworkParticipant> participant1 = instance.getNetworkParticipant(null,null, networkParticipant.getName(),null,null,null,null, null);
        assertEquals(networkParticipant.getId(), participant1.get(0).getId());
        assertEquals(networkParticipant.getName(), participant1.get(0).getName());
    }

    @Test
    public void getAllNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant("Jeff Corporation"));

        List<NetworkParticipant>  allNetworkParticipants = instance.getNetworkParticipant(null,null,null,null,null,null,null, null);
        assertTrue(allNetworkParticipants.size() > 0);
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant("Jeff Corporation");
        assertEquals(participant.getName(), instance.addNetworkParticipant(participant).getName());
    }

    @Test
    public void deleteNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant("Jeff Corporation"));
        instance.deleteNetworkParticipant(networkParticipant.getId());
    }

    @Test
    public void updateNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant("Jeff Corporation"));

        networkParticipant.setName("Sample Update");
        NetworkParticipant networkParticipant1 = instance.updateNetworkParticipant(networkParticipant, networkParticipant.getId());
        assertEquals("Sample Update" , networkParticipant1.getName());
    }

    private NetworkParticipant buildNetworkParticipant(String name) {
        Address address = Address.builder().city("Parsippany").subdivision("New Jersey").country("United States").build();
        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Jeffrey Getzin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        return NetworkParticipant.builder().name(name).identifier(identifiers).address(addresses).build();
    }

}