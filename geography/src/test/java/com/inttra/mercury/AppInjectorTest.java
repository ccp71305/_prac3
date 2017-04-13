package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.country.persistence.mapper.aurora.CountryMyBatisQueryBuilder;
import com.inttra.mercury.location.persistence.mapper.aurora.LocationMyBatisQueryBuilder;
import com.inttra.mercury.subdivision.persistence.mapper.aurora.SubdivisionMyBatisQueryBuilder;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.subdivision.model.Subdivision;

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

        //Instance of Transact for different models

        // Country
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Country>>() {});

        // Location
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Location>>() {});

        // Subdivision
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>() {})
              .annotatedWith(TransactXMLImpl.class).to(new TypeLiteral<TransactWithSQL<Subdivision>>() {});

        // Map Binder for Aurora DB MyBatis Query Builder Implementations
        MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Country.class).to(CountryMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Subdivision.class).to(SubdivisionMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Location.class).to(LocationMyBatisQueryBuilder.class);

    }
}