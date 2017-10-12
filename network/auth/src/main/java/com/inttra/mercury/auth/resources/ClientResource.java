package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import com.inttra.mercury.auth.persistence.ClientDao;
import lombok.extern.slf4j.Slf4j;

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
@Slf4j
public class ClientResource {
    private final ClientDao persistenceLayer;

    @Inject
    public ClientResource(ClientDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{clientId}")
    public Client getClient(@PathParam("clientId") String clientId) {
        //ToDo: need to decrypt Client Secret
        return persistenceLayer.getClient(clientId);
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    public Client addClient(Client client) {
        //ToDo: need to encrypt Client Secret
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
        //ToDo: need to encrypt Client Secret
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

    @POST
    @Timed
    @Path("/{clientId}/roles")
    public void addClientRole(@PathParam("clientId") String clientId, List<ClientRole> clientRoles) {
        for (ClientRole clientRole : clientRoles) {
            if (!(clientRole.getClientId().equals(clientId))) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }

        for (ClientRole clientRole : clientRoles) {
            persistenceLayer.addClientRole(clientRole);
        }
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{clientId}/roles")
    public List<ClientRole> getClientRoles(@PathParam("clientId") String clientId) {
        //ToDo: need to decrypt Client Secret
        return persistenceLayer.getClientRoles(clientId);
    }

    @DELETE
    @Timed
    @Path("/{clientId}/roles")
    public void deleteClientRoles(String clientId) {
        persistenceLayer.deleteClientRoles(clientId);
    }
}
