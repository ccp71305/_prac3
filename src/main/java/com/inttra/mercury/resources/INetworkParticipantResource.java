package com.inttra.mercury.resources;

import com.inttra.mercury.model.networkparticipant.INetworkParticipant;

/**
 * Represents a web service resource that can fetch a {@link INetworkParticipant} entity.
 */
public interface INetworkParticipantResource {

  /**
   * Fetches the {@link INetworkParticipant} entity that corresponds to the specified
   * uuid parameter.
   *
   * @param uuid the uuid of the desired network participant.
   *
   * @return the INetworkParticipant if found, or null otherwise.
   */
  INetworkParticipant getNetworkParticipant(String uuid);
}
