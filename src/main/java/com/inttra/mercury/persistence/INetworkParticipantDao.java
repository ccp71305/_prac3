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
   * @param guid
   * @return
   */
  NetworkParticipant getNetworkParticipant(String guid) throws IOException;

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
