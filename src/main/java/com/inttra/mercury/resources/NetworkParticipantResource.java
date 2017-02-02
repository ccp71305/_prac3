package com.inttra.mercury.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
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
 * Is bound to the path "/network-participant/{uuid}", where uuid is the UUID of the desired
 * resource.
 */
@Singleton
@Path("/network-participant/{uuid}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NetworkParticipantResource implements INetworkParticipantResource {

  private final INetworkParticipantDao persistenceLayer;

  @Inject
  public NetworkParticipantResource(INetworkParticipantDao persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }


  /**
   * {@inheritDoc}
   */
  @GET
  public NetworkParticipant getNetworkParticipant(@PathParam("uuid") String uuid) {
    try {
      return persistenceLayer.getNetworkParticipant(UUID.fromString(uuid));
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }
}
