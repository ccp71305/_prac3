package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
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
import java.util.UUID;

import static org.junit.Assert.assertEquals;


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
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant networkParticipant1 = addNetworkParticipant((String) id, (String) addressId);

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(networkParticipant1.getId());
        final int networkParticipantId = networkParticipant.getId();
        assertEquals(1, networkParticipantId);
    }


    @Test
    public void addNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        addNetworkParticipant(id, addressId);
    }

    private NetworkParticipant addNetworkParticipant(String id, String addressId) throws IOException, ParseException {
        NetworkParticipant participant = buildNetworkParticipant(id, addressId);
        assertEquals(participant.getId(), persistenceLayer.addNetworkParticipant(participant).getId());
        return participant;
    }

    @Test
    public void replaceNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        addNetworkParticipant(id, addressId);

        NetworkParticipant participant1 = buildNetworkParticipant(id, addressId);
        assertEquals(participant1.getName(), persistenceLayer.replaceNetworkParticipant(participant1).getName());
    }

    private NetworkParticipant buildNetworkParticipant(String id, String addressId) {
        Address address = new Address();
        address.setId(1);
        address.setCity("Parsippany");
        address.setSubdivision("New Jersey");
        address.setCountry("United States");

        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.Sample);
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Admin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setName("Sample Corporation");
        participant.setIdentifier(identifiers);
        participant.setAddress(addresses);
        return participant;
    }

}