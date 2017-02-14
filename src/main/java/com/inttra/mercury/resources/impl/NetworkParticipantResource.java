package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.resources.INetworkParticipantResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.text.ParseException;


/**
 * Singleton instance of the web service that fetches INetworkParticipant entities by UUID.
 *
 * Is bound to the path "/network-participant/{uuid}", where uuid is the UUID of the desired
 * resource.
 */
@Singleton
@Path("/network/reference/participants")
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
  @Timed
  @Path("/{id}")
  public NetworkParticipant getNetworkParticipant(@PathParam("id") String id) {
    try {
      return persistenceLayer.getNetworkParticipantById(id);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    } catch (ParseException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }


  /**
   * {@inheritDoc}
   *
   * {@see https://stormpath.com/blog/put-or-post}
   */
  @PUT
  public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant) {
    try {
      return persistenceLayer.replaceNetworkParticipant(networkParticipant);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }

}
