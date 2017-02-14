package com.inttra.mercury.persistence;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import java.io.IOException;
import java.text.ParseException;

/**
 *
 */
public interface INetworkParticipantDao {

  /**
   *
   * @param id
   * @return
   */
  NetworkParticipant getNetworkParticipantById(String id) throws IOException, ParseException;

  /**
   * 
   * @param networkParticipant
   * @return
   * @throws IOException
   */
  void addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException;


  /**
   *
   * @param networkParticipant
   * @return
   * @throws IOException
   */
  NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
      throws IOException;
}
