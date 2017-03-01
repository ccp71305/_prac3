package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.IntegrationProfileResource;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

  protected void configure() {
    bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
    bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
    bind(ITransact.class).to(MongoTransact.class);
  }
}
