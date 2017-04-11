package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * NetworkParticipantDaoTest - Test class for Network Participant Persistence via INetworkParticipantDao
 */
@Category(IntegrationTest.class)
public class NetworkParticipantDaoTest {

    private static NetworkParticipantDao persistenceLayer;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        persistenceLayer = injector.getInstance(NetworkParticipantDao.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        addNetworkParticipant((String) id, (String) addressId);

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(id);
        final String networkParticipantId = networkParticipant.getId();
        assertEquals(id, networkParticipantId);
    }


    @Test
    public void addNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        addNetworkParticipant(id, addressId);
    }

    private void addNetworkParticipant(String id, String addressId) throws IOException, ParseException {
        NetworkParticipant participant = buildNetworkParticipant(id, addressId);
        assertEquals(participant.getId(), persistenceLayer.addNetworkParticipant(participant).getId());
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
        address.setId(addressId);
        address.setCity("Parsippany");
        address.setSubdivision("New Jersey");
        address.setCountry("United States");

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.Empty);
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Jeffrey Getzin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(id);
        participant.setName("Jeff Corporation");
        participant.setIdentifier(networkParticipantIdentifierTypeIdentifier);
        participant.setAddress(address);
        return participant;
    }

}