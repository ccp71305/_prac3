package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.model.aurora.builder.country.CountryMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileFormatJDBCTransact;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileJDBCTransact;
import com.inttra.mercury.model.aurora.builder.location.LocationMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.subdivision.SubdivisionMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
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
import org.skife.jdbi.v2.DBI;
import com.inttra.mercury.persistence.*;
import com.inttra.mercury.persistence.impl.*;
import com.inttra.mercury.resources.*;
import com.inttra.mercury.resources.impl.*;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    private NetworkParticipantServiceConfiguration configuration;
    private DBI dbi;

    public AppInjector(NetworkParticipantServiceConfiguration configuration, DBI dbi) {
        this.configuration = configuration;
        this.dbi = dbi;
    }

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    protected void configure() {

        bind(NetworkParticipantServiceConfiguration.class).toInstance(configuration);

        //bind(AuroraDBClient.class);

        bind(IAuroraDBClient.class).to(AuroraDBClient.class);

        bind(ITransact.class).to(MongoTransact.class);

        // Dynamo DB Connector Package
        bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

        // Transact Implementation Type for Persistence
        bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithSQL.class);

        //Instance of Transact for different models

        // Country
        bind(ICountryDao.class).to(CountryDaoImpl.class);
        bind(ICountryResource.class).to(CountryResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Country>>() {});

        // Location
        bind(ILocationDao.class).to(LocationDaoImpl.class);
        bind(ILocationResource.class).to(LocationResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Location>>() {});

        // Subdivision
        bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
        bind(ISubdivisionResource.class).to(SubdivisionResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Subdivision>>() {});

        // Network Participant
        bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
        bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<NetworkParticipant>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<NetworkParticipant>>() {});

        //Integration Profile

        bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
        bind(IIntegrationProfileFormatDao.class).to(IntegrationProfileFormatDaoImpl.class);
        bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
        bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<IntegrationProfile>>() {})
              .annotatedWith(TransactJavaImpl.class).to(new TypeLiteral<Transact<IntegrationProfile>>() {});
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<IntegrationProfileFormat>>() {})
              .annotatedWith(TransactJavaImpl.class).to(new TypeLiteral<Transact<IntegrationProfileFormat>>() {});


        // Map Binder for Dynamo DB Item Builder Implementations
        MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
        myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
        myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
        myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
        myBinder.addBinding(Location.class).to(LocationItemBuilder.class);

        // Map Binder for Aurora DB MyBatis Query Builder Implementations
        MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(NetworkParticipant.class).to(NetworkParticipantMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Country.class).to(CountryMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Subdivision.class).to(SubdivisionMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Location.class).to(LocationMyBatisQueryBuilder.class);

        MapBinder<Class, IMyBatisJDBCTransact> jdbcTransactMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
        jdbcTransactMap.addBinding(IntegrationProfile.class).to(IntegrationProfileJDBCTransact.class);
        jdbcTransactMap.addBinding(IntegrationProfileFormat.class).to(IntegrationProfileFormatJDBCTransact.class);

        // Message Format
        bind(Format.class);
        bind(FormatDao.class);
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Format>>() {})
                .to(new TypeLiteral<TransactWithSQL<Format>>() {});
    }

    @Provides
    public DBI provideDBI() {
        return dbi;
    }
}