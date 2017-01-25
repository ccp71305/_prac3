package com.inttra.mercury.persistence.impl;

import com.google.inject.Singleton;
import com.inttra.mercury.persistence.IPersistenceLayer;
import com.inttra.mercury.persistence.networkparticipant.INetworkParticipant;
import com.inttra.mercury.persistence.networkparticipant.impl.NetworkParticipant;
import java.util.UUID;


@Singleton
public class PersistenceLayerImpl implements IPersistenceLayer {

  public INetworkParticipant getNetworkParticipant(final UUID guid) {
    return new NetworkParticipant();
  }
}
