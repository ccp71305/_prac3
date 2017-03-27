package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.model.FormatQueryBuilder;
import com.inttra.mercury.message.persistence.FormatDao;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjectorTest extends AbstractModule {

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    public void configure() {

        bind(IAuroraDBClient.class).to(AuroraDBClient.class);

        // Transact Implementation Type for Persistence
        bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithSQL.class);

        //Instance of Transact for different models
        bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Format>>() {})
                .to(new TypeLiteral<TransactWithSQL<Format>>() {});

        // Map Binder for Aurora DB MyBatis Query Builder Implementations
        MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
        myBatisQueryBuilderMap.addBinding(Format.class).to(FormatQueryBuilder.class);

    }
}