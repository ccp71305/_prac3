package com.inttra.mercury.authentication.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.model.Client;
import com.inttra.mercury.authentication.persistence.AuthenticationDao;
import lombok.extern.java.Log;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Singleton
@Path("/client")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class AuthenticationResource {
    private final AuthenticationDao persistenceLayer;

    @Inject
    public AuthenticationResource(AuthenticationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{clientId}")
    public Client getClient(@PathParam("clientId") String clientId) {
        return persistenceLayer.getClient(clientId);
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public List<Client> getClients() {
        return persistenceLayer.getAllClients();
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    public Client addClient(Client client) {
        return persistenceLayer.createClient(client);
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @PUT
    @Path("/{clientId}")
    @Timed
    public Client updateClient(Client client, @PathParam("clientId") String clientId) {
        if (clientId == client.getClientId()) {
            return persistenceLayer.updateClient(client);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @DELETE
    @Path("/{clientId}")
    @Timed
    public void deleteClient(@PathParam("clientId") String clientId) {
        persistenceLayer.delete(clientId);
    }

}
