package com.inttra.mercury.persistence;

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
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;


/**
 * NetworkParticipantDaoImplTest - Test class for Network Participant Persistence via INetworkParticipantDao
 */
public class NetworkParticipantDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

    private INetworkParticipantDao persistenceLayer;

    @Before
    public void beforeEach() {
        final Injector injector = Guice.createInjector(new NetworkParticipantDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        addNetworkParticipant();

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(SAMPLE_UUID_STRING);
        final String networkParticipantId = networkParticipant.getId();
        assertEquals(SAMPLE_UUID_STRING, networkParticipantId);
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

        assertEquals(participant.getId(), persistenceLayer.addNetworkParticipant(participant).getId());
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

        assertEquals(participant.getId(), persistenceLayer.addNetworkParticipant(participant).getId());

        NetworkParticipant participant1 = new NetworkParticipant()
                .setId(SAMPLE_UUID_STRING)
                .setName("Test Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address()
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant1.getName(), persistenceLayer.replaceNetworkParticipant(participant1).getName());
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
//      bind(ITransact.class).to(TransactWithMapper.class);
            bind(new TypeLiteral<ITransact<NetworkParticipant>>() {
            }).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>() {
            });
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.subdivision.Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.location.Location.class.getName()).to(LocationItemBuilder.class);

        }
    }
}