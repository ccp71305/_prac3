package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.dynamodb.Transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.CountryResource;
import com.inttra.mercury.resources.impl.LocationResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    protected void configure() {
        // Country
        bind(ICountryDao.class).to(CountryDaoImpl.class);
        bind(ICountryResource.class).to(CountryResource.class);

        // Location
        bind(ILocationDao.class).to(LocationDaoImpl.class);
        bind(ILocationResource.class).to(LocationResource.class);

        // Subdivision
        bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
        bind(ISubdivisionResource.class).to(SubdivisionResource.class);

        // Network Participant
        bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
        bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);

        bind(ITransact.class).to(MongoTransact.class);

        // Dynamo DB Connector Package
        bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<NetworkParticipant>>() {})
                .to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>() {});
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {})
                .to(new TypeLiteral<TransactWithDocument<Country>>() {});
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>() {})
                .to(new TypeLiteral<TransactWithDocument<Subdivision>>() {});
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {})
                .to(new TypeLiteral<TransactWithDocument<Location>>() {});

        // Map Binder for Dynamo DB Item Builder Implementations
        MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
        myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
        myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
        myBinder.addBinding(Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
        myBinder.addBinding(Location.class.getName()).to(LocationItemBuilder.class);
    }
}