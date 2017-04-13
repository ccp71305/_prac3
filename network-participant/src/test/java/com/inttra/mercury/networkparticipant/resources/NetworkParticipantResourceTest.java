package com.inttra.mercury.networkparticipant.resources;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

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
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant());

        NetworkParticipant participant1 = instance.getNetworkParticipant(networkParticipant.getId());
        assertEquals(networkParticipant.getId(), participant1.getId());
        assertEquals(networkParticipant.getName(), participant1.getName());
    }

    @Test
    public void getAllNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant());

        List<NetworkParticipant>  allNetworkParticipants = instance.getAllNetworkParticipants();
        assertTrue(allNetworkParticipants.size() > 0);
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant();
        assertEquals(participant.getName(), instance.addNetworkParticipant(participant).getName());
    }

    @Test
    public void deleteNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant());
        instance.deleteNetworkParticipant(networkParticipant.getId());
    }

    @Test
    public void updateNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = instance.addNetworkParticipant(buildNetworkParticipant());

        networkParticipant.setName("Sample Update");
        NetworkParticipant networkParticipant1 = instance.updateNetworkParticipant(networkParticipant);
        assertEquals("Sample Update" , networkParticipant1.getName());
    }

    private NetworkParticipant buildNetworkParticipant() {
        Address address = Address.builder().id(1).city("Parsippany").subdivision("New Jersey").country("United States").build();
        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier.setType(NetworkParticipantIdentifierType.Sample);
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Jeffrey Getzin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        return NetworkParticipant.builder().id(1).name("Jeff Corporation").identifier(identifiers).address(addresses).build();
    }

}