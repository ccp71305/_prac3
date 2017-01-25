package com.inttra.mercury.persistence;

import com.inttra.mercury.model.networkparticipant.INetworkParticipant;

import java.util.UUID;

/**
 *
 */
public interface INetworkParticipantDao {

  /**
   *
   * @param guid
   * @return
   */
  INetworkParticipant getNetworkParticipant(UUID guid);
}
