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
import org.apache.ibatis.exceptions.PersistenceException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Client Resource - Supports managing a client for a network participant
 */
@Singleton
@Path("/clients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ClientResource {
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";

    private final ClientDao persistenceLayer;
    private final CryptoLib cryptoLib;

    @Inject
    public ClientResource(ClientDao persistenceLayer, CryptoLib cryptoLib) {
        this.persistenceLayer = persistenceLayer;
        this.cryptoLib = cryptoLib;
    }

    @POST
    @Timed
    @Path("/register")
    public Client registerClient(Client client) {
        return null;
    }

    /**
     * get client for a client id
     */
    @GET
    @Timed
    @Path("/{clientId}")
    public Client getClient(@PathParam("clientId") String clientId) {
        Client client = persistenceLayer.getClient(clientId);
        List<ClientRole> clientRoles = persistenceLayer.getClientRoles(clientId);
        if (clientRoles != null) {
            client.setRoles(clientRoles.stream().map(ClientRole::getRole).collect(Collectors.toSet()));
        }
        return client;
    }

    @POST
    @Timed
    public Client addClient(Client client) {
        try {
            client.setClientSecret(cryptoLib.hash(client.getClientSecret()));
            Client createdClient = persistenceLayer.createClient(client);

            try {
                if (client.getRoles() != null && client.getRoles().size() > 0) {
                    createdClient.setRoles(new HashSet<>());
                    client.getRoles().forEach(role -> {
                        ClientRole clientRole = ClientRole.builder().clientId(client.getClientId()).role(role).effectiveStartDateUtc(new Date()).lastModifiedDateUtc(new Date()).build();
                        persistenceLayer.addClientRole(clientRole);
                        createdClient.getRoles().add(role);
                    });
                }
            } catch (PersistenceException pe) {
                persistenceLayer.delete(createdClient.getClientId());
                throw new WebApplicationException(ROLE_CREATION_FAILED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }

            createdClient.setClientSecret(client.getClientSecret());
            return createdClient;
        } catch (PersistenceException pe) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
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
        persistenceLayer.deleteClientRoles(clientId);
        persistenceLayer.delete(clientId);
    }

    @GET
    @Timed
    @Path("/{clientId}/roles")
    public List<ClientRole> getClientRoles(@PathParam("clientId") String clientId) {
        return persistenceLayer.getClientRoles(clientId);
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

    @DELETE
    @Timed
    @Path("/{clientId}/roles")
    public void deleteClientRoles(String clientId) {
        persistenceLayer.deleteClientRoles(clientId);
    }
}
