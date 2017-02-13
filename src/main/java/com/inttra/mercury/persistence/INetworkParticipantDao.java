package com.inttra.mercury.persistence;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import java.io.IOException;
import java.util.UUID;

/**
 *
 */
public interface INetworkParticipantDao {

  /**
   *
   * @param id
   * @return
   */
  NetworkParticipant getNetworkParticipant(String id) throws IOException;

  /**
   * 
   * @param networkParticipant
   * @return
   * @throws IOException
   */
  int addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException;


  /**
   *
   * @param networkParticipant
   * @return
   * @throws IOException
   */
  NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
      throws IOException;
}
