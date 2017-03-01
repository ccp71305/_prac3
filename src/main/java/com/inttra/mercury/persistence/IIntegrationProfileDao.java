package com.inttra.mercury.persistence;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import java.io.IOException;
import java.util.UUID;

/**
 *
 */
public interface IIntegrationProfileDao {

  /**
   *
   * @param guid
   * @return
   */
  IntegrationProfile getNetworkParticipant(UUID guid) throws IOException;

  /**
   * 
   * @param networkParticipant
   * @return
   * @throws IOException
   */
  int addNetworkParticipant(IntegrationProfile networkParticipant) throws IOException;
}
