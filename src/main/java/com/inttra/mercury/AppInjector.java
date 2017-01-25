package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;


class AppInjector extends AbstractModule {

  protected void configure() {
    bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
  }
}
