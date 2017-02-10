package com.inttra.mercury.resources;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

/**
 * Represents a web service resource that can fetch a {@link NetworkParticipant} entity.
 */
public interface INetworkParticipantResource {

  /**
   * Fetches the {@link NetworkParticipant} entity that corresponds to the specified
   * uuid parameter.
   *
   * @param id the uuid of the desired network participant.
   *
   * @return the INetworkParticipant if found, or null otherwise.
   */
  NetworkParticipant getNetworkParticipant(String id);

  NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant);
}
