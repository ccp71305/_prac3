package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjectorTest extends AbstractModule {

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    public void configure() {

        bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

        bind(ITransact.class).to(MongoTransact.class);

        // Dynamo DB Connector Package
        bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

        // Transact Implementation Type for Persistence
        bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithSQL.class);

        //Instance of Transact for different models

        // Network Participant
        bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
        bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<NetworkParticipant>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<NetworkParticipant>>() {});

        // Map Binder for Dynamo DB Item Builder Implementations
        MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
        myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);

        // Map Binder for Aurora DB MyBatis Query Builder Implementations
        MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(NetworkParticipant.class).to(NetworkParticipantMyBatisQueryBuilder.class);

    }
}