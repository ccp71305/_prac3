package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.Transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantIdentifierType;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 */
public class NetworkParticipantResourceTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

    private INetworkParticipantResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(INetworkParticipantResource.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        NetworkParticipant participant = new NetworkParticipant()
                .setId(SAMPLE_UUID_STRING)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = instance.getNetworkParticipant(SAMPLE_UUID_STRING);
        assertEquals(participant.getId(), participant1.getId());
        assertEquals(participant.getName(), participant1.getName());
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        NetworkParticipant participant = new NetworkParticipant()
                .setId(SAMPLE_UUID_STRING)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());
    }

    @Test
    public void replaceNetworkParticipant() throws Exception {
        NetworkParticipant participant = new NetworkParticipant()
                .setId(SAMPLE_UUID_STRING)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = new NetworkParticipant()
                .setId(SAMPLE_UUID_STRING)
                .setName("New Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("New Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant1.getName(), instance.addNetworkParticipant(participant1).getName());
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
            bind(new TypeLiteral<ITransact<NetworkParticipant>>() {}).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>() {});
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.subdivision.Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.location.Location.class.getName()).to(LocationItemBuilder.class);

        }
    }

    /**
     * Fake DAO for unit testing
     */
    private static class FakeDao implements INetworkParticipantDao {
        public NetworkParticipant getNetworkParticipantById(String id) {
            NetworkParticipant participant = new NetworkParticipant();
            participant.setStatus("My Awesome Status");
            return participant;
        }

        public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
            return null;
        }

        @Override
        public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
                throws IOException {
            return null;
        }
    }
}