package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantIdentifierType;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class NetworkParticipantResourceTest {

    private static INetworkParticipantResource instance;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        instance = injector.getInstance(INetworkParticipantResource.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = new NetworkParticipant()
                .setId(id)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                      .setType(NetworkParticipantIdentifierType.Empty)
                      .setCreatedBy("Jeffrey Getzin")
                      .setValue("Fred"))
                .setAddress(new Address()
                      .setId(addressId)
                      .setCity("Parsippany")
                      .setSubdivision("New Jersey")
                      .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = instance.getNetworkParticipant(id);
        assertEquals(participant.getId(), participant1.getId());
        assertEquals(participant.getName(), participant1.getName());
    }

    @Test
    public void addNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = new NetworkParticipant()
                .setId(id)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                      .setType(NetworkParticipantIdentifierType.Empty)
                      .setCreatedBy("Jeffrey Getzin")
                      .setValue("Fred"))
                .setAddress(new Address()
                      .setId(addressId)
                      .setCity("Parsippany")
                      .setSubdivision("New Jersey")
                      .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());
    }

    @Test
    public void replaceNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        NetworkParticipant participant = new NetworkParticipant()
                .setId(id)
                .setName("Jeff Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                      .setId(addressId)
                      .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant.getId(), instance.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = new NetworkParticipant()
                .setId(id)
                .setName("New Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("New Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setId(addressId)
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
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);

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