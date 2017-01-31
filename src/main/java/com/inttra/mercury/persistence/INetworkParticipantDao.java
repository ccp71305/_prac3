package com.inttra.mercury.persistence;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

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
  NetworkParticipant getNetworkParticipant(UUID guid);
}
