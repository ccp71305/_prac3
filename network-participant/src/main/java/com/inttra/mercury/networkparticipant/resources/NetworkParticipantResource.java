package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NetworkParticipantResource {

    private final NetworkParticipantDao persistenceLayer;

    @Inject
    public NetworkParticipantResource(NetworkParticipantDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public NetworkParticipant getNetworkParticipant(@PathParam("id") int id) {
        try {
            return persistenceLayer.getNetworkParticipantById(id);
        } catch (IOException e) {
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
    public List<NetworkParticipant> getAllNetworkParticipants() {
        try {
            return persistenceLayer.getAllNetworkParticipants();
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
    @PUT
    @Timed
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
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) {
        try {
            return persistenceLayer.addNetworkParticipant(networkParticipant);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

}
