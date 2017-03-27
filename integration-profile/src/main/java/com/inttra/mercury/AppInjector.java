package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.persistence.impl.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileFormatResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    protected void configure() {

        // Integration Profile
        bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
        bind(IIntegrationProfileFormatDao.class).to(IntegrationProfileFormatDaoImpl.class);
        bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
        bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);
//      bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<IntegrationProfile>>() {})
//            .to(new TypeLiteral<TransactWithDocument<IntegrationProfile>>() {});
//
//      // Map Binder for Dynamo DB Item Builder Implementations
//      MapBinder<Class, IDynamoDBItemBuilder> myBinder =
//            MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
//      myBinder.addBinding(IntegrationProfile.class).to(IntegrationProfileItemBuilder.class);

    }
}
