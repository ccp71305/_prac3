package com.inttra.mercury.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;


/**
 *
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
   *
   * @param uuid
   *
   * @return
   */
  @GET
  public INetworkParticipant getNetworkParticipant(@PathParam("uuid") String uuid) {
    return persistenceLayer.getNetworkParticipant(UUID.fromString(uuid));
  }
}
