package com.inttra.mercury.resources;

import com.inttra.mercury.persistence.IPersistenceLayer;
import com.inttra.mercury.persistence.networkParticipant.INetworkParticipant;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;


@Path("/network-participant/{uuid}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NetworkParticipantResource {

  private IPersistenceLayer persistenceLayer;

  public NetworkParticipantResource(IPersistenceLayer persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }


  @GET
  public INetworkParticipant getNetworkParticipant(@PathParam("uuid") String uuid) {
    return persistenceLayer.getNetworkParticipant(UUID.fromString(uuid));
  }
}
