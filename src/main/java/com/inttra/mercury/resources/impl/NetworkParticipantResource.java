package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.resources.INetworkParticipantResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.text.ParseException;


/**
 * {@inheritDoc}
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
    @Override
    public NetworkParticipant getNetworkParticipant(@PathParam("id") String id) {
        try {
            return persistenceLayer.getNetworkParticipantById(id);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }




    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/ping")
    @Override
    public Response ping() {
        return Response.ok("{\"healthy\":\"true\"}", MediaType.APPLICATION_JSON).build();
    }


    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @PUT
    @Timed
    @Override
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant) {
        try {
            return persistenceLayer.replaceNetworkParticipant(networkParticipant);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    @Override
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) {
        try {
            return persistenceLayer.addNetworkParticipant(networkParticipant);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

}
