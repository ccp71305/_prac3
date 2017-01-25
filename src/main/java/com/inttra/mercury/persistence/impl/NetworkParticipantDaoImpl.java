package com.inttra.mercury.persistence.impl;

import com.google.inject.Singleton;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import com.inttra.mercury.model.networkparticipant.impl.NetworkParticipant;
import java.util.UUID;


@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

  public INetworkParticipant getNetworkParticipant(final UUID guid) {
    return new NetworkParticipant();
  }
}
