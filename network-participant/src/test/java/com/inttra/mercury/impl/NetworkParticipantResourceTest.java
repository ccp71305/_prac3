package com.inttra.mercury.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.AppInjectorTest;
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
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class NetworkParticipantResourceTest {

    private static NetworkParticipantResource instance;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        instance = injector.getInstance(NetworkParticipantResource.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = buildNetworkParticipant(id, addressId);
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = instance.getNetworkParticipant(1);
        assertEquals(participant.getId(), participant1.getId());
        assertEquals(participant.getName(), participant1.getName());
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = buildNetworkParticipant(id, addressId);
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());
    }

    @Test
    public void replaceNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = buildNetworkParticipant(id, addressId);
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = buildNetworkParticipant(id, addressId);
        assertEquals(participant1.getName(), instance.addNetworkParticipant(participant1).getName());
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
        networkParticipantIdentifierTypeIdentifier.setCreatedBy("Jeffrey Getzin");
        networkParticipantIdentifierTypeIdentifier.setValue("Fred");

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier);

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setName("Jeff Corporation");
        participant.setIdentifier(identifiers);
        participant.setAddress(addresses);
        return participant;
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(NetworkParticipantResource.class).to(NetworkParticipantResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(NetworkParticipantDao.class).to(NetworkParticipantDao.class);
            bind(new TypeLiteral<ITransact<NetworkParticipant>>() {}).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>() {});
        }
    }

}