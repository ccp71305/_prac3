package com.inttra.mercury.resources;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

/**
 * Represents a web service resource that can fetch a {@link IntegrationProfile} entity.
 */
public interface IIntegrationProfileResource {

  /**
   * Fetches the {@link IntegrationProfile} entity that corresponds to the specified
   * uuid parameter.
   *
   * @param uuid the uuid of the desired network participant.
   *
   * @return the INetworkParticipant if found, or null otherwise.
   */
  IntegrationProfile getNetworkParticipant(String uuid);
}
