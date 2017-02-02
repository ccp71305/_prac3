package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.NetworkParticipantResource;


/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

  protected void configure() {
    bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
    bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
    bind(ITransact.class).to(MongoTransact.class);
  }
}
