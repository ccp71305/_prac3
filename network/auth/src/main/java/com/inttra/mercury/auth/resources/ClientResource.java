package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.security.CryptoLib;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * Client Resource - Supports managing a client for a network participant
 */
@Singleton
@Path("/clients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ClientResource {
    private final ClientDao persistenceLayer;
    private final CryptoLib cryptoLib;

    @Inject
    public ClientResource(ClientDao persistenceLayer, CryptoLib cryptoLib) {
        this.persistenceLayer = persistenceLayer;
        this.cryptoLib = cryptoLib;
    }

    /**
     * get client for a client id
     */
    @GET
    @Timed
    @Path("/{clientId}")
    public Client getClient(@PathParam("clientId") String clientId) {
        return persistenceLayer.getClient(clientId);
    }

    @POST
    @Timed
    public Client addClient(Client client) {
        client.setClientSecret(cryptoLib.hash(client.getClientSecret()));
        return persistenceLayer.createClient(client);
    }

    @PUT
    @Path("/{clientId}")
    @Timed
    public Client updateClient(Client client, @PathParam("clientId") String clientId) {
        if (clientId == client.getClientId()) {
            if (!(Strings.isNullOrEmpty(client.getClientSecret()))) {
                client.setClientSecret(cryptoLib.hash(client.getClientSecret()));
            }
            return persistenceLayer.updateClient(client);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

    }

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

    @GET
    @Timed
    @Path("/{clientId}/roles")
    public List<ClientRole> getClientRoles(@PathParam("clientId") String clientId) {
        return persistenceLayer.getClientRoles(clientId);
    }

    @DELETE
    @Timed
    @Path("/{clientId}/roles")
    public void deleteClientRoles(String clientId) {
        persistenceLayer.deleteClientRoles(clientId);
    }
}
