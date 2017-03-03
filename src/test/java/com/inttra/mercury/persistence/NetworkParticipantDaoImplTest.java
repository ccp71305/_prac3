package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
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

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * NetworkParticipantDaoImplTest - Test class for Network Participant Persistence via INetworkParticipantDao
 */
public class NetworkParticipantDaoImplTest {

    private INetworkParticipantDao persistenceLayer;

    @Before
    public void beforeEach() {
        final Injector injector = Guice.createInjector(new NetworkParticipantDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(INetworkParticipantDao.class);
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
        NetworkParticipant participant = new NetworkParticipant()
                        .setId(id)
                        .setName("Jeff Corporation")
                        .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                                .setType(NetworkParticipantIdentifierType.Empty)
                                .setCreatedBy("Jeffrey Getzin")
                                .setValue("Fred"))
                        .setAddress(new Address().setId(addressId)
                                .setCity("Parsippany")
                                .setSubdivision("New Jersey")
                                .setCountry("United States"));

        assertEquals(participant.getId(), persistenceLayer.addNetworkParticipant(participant).getId());
    }

    @Test
    public void replaceNetworkParticipant() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        addNetworkParticipant(id, addressId);

        NetworkParticipant participant1 = new NetworkParticipant()
                .setId(id)
                .setName("Test Corporation")
                .setIdentifier(new Identifier<NetworkParticipantIdentifierType>()
                        .setType(NetworkParticipantIdentifierType.Empty)
                        .setCreatedBy("Jeffrey Getzin")
                        .setValue("Fred"))
                .setAddress(new Address().setId(addressId)
                        .setCity("Parsippany")
                        .setSubdivision("New Jersey")
                        .setCountry("United States"));
        assertEquals(participant1.getName(), persistenceLayer.replaceNetworkParticipant(participant1).getName());
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {

            bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);

            MapBinder<String, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), String.class, IMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantMyBatisQueryBuilder.class);

            bind(new TypeLiteral<ITransact<NetworkParticipant>>() {
            }).to(new TypeLiteral<TransactWithSQL<NetworkParticipant>>() {
            });

/*
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
            //      bind(ITransact.class).to(TransactWithMapper.class);

            bind(new TypeLiteral<ITransact<NetworkParticipant>>() {
            }).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>() {
            });

            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.subdivision.Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.location.Location.class.getName()).to(LocationItemBuilder.class);
*/

        }
    }
}