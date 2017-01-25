package com.inttra.mercury.persistence;

import com.inttra.mercury.persistence.networkparticipant.INetworkParticipant;

import java.util.UUID;

public interface IPersistenceLayer {
  INetworkParticipant getNetworkParticipant(UUID guid);
}
