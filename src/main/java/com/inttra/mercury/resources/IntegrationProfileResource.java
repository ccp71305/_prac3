package com.inttra.mercury.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import java.io.IOException;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;


/**
 * Singleton instance of the web service that fetches INetworkParticipant entities by UUID.
 *
 * Is bound to the path "/integration-profile/{uuid}", where uuid is the UUID of the desired
 * resource.
 */
@Singleton
@Path("/integration-profile/{uuid}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IntegrationProfileResource implements IIntegrationProfileResource {

  private final IIntegrationProfileDao persistenceLayer;

  @Inject
  public IntegrationProfileResource(IIntegrationProfileDao persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }


  /**
   * {@inheritDoc}
   */
  @GET
  public IntegrationProfile getNetworkParticipant(@PathParam("uuid") String uuid) {
    try {
      return persistenceLayer.getNetworkParticipant(UUID.fromString(uuid));
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }
}
