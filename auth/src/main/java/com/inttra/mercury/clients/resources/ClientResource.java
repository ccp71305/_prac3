package com.inttra.mercury.clients.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.misc.RandomGenerator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;


import java.io.IOException;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.auth.resources.AuthResource.INTTRA_COMPANY_ID;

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
    public static final String CLIENT_CREATION_FAILED_ERROR_MESSAGE = "Client Creation Failed";
    public static final String CLIENT_ALREADY_EXISTS_ERROR_MESSAGE = "Client Already Exists";
    public static final String CLIENT_DOES_NOT_EXIST_ERROR_MESSAGE = "Client Does Not Exist";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String MISSING_EMAIL_ERROR_MESSAGE = "Missing Customer Email Address";
    public static final String EMAIL_ADDRESS_IS_INVALID = "Email Address is Invalid";
    public static final String ROLES_MISSING_ERROR_MESSAGE = "Roles Missing";
    public static final String SECRET_UPDATE_ERROR_MESSAGE = "Reset Password Failed";

    public static final String FIXED_TIMEOUT = "FixedTimeout";
    public static final int TOKEN_TTL = 43200; //Token Validity set for 1 Day (24*60*60)
    public static final String EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE = "Email Communication Failed";

    private final ClientDao persistenceLayer;
    private final CryptoLib cryptoLib;
    private final EmailValidator emailValidator;
    private final EmailClient emailClient;
    private final TemplateEngine templateEngine;
    private final EntitlementsService entitlementsService;
    private final ClientService clientService;

    @Inject
    public ClientResource(ClientDao persistenceLayer, CryptoLib cryptoLib, EmailValidator emailValidator, EmailClient emailClient, TemplateEngine templateEngine, EntitlementsService entitlementsService, ClientService clientService) {
        this.persistenceLayer = persistenceLayer;
        this.cryptoLib = cryptoLib;
        this.emailValidator = emailValidator;
        this.emailClient = emailClient;
        this.templateEngine = templateEngine;
        this.entitlementsService = entitlementsService;
        this.clientService = clientService;
    }

    @POST
    @Timed
    @Path("/register")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client registerClient(@Context SecurityContext securityContext, Client client) {
        validateClientBeforeCreate(client);

        InttraPrincipal currentUser = (InttraPrincipal) securityContext.getUserPrincipal();

        String clientId = client.getCompanyId() + "-" + RandomGenerator.generateRandomInt();
        String clientSecret = RandomGenerator.generate();

        client.setClientId(clientId);
        client.setClientSecret(clientSecret);
        client.setClientType("API_Client");
        client.setTokenExpiryType(FIXED_TIMEOUT);
        client.setTokenTtl(TOKEN_TTL);
        client.setStatus(Status.ACTIVE);
        client.setCreatedBy(currentUser.getId());
        client.setCreatedDateUtc(new Date());

        Client createdClient = this.addClient(client);

        try {
            client.setClientSecret(clientSecret);
            sendClientSetupEmail(client);
        } catch (TemplateException | IOException e) {
            log.error(EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, e);
            persistenceLayer.delete(client.getClientId());
            throw new WebApplicationException(EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }

        return createdClient;
    }

    @POST
    @Timed
    @Path("/{clientId}/resetpassword")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client resetPassword(@Context SecurityContext securityContext, @PathParam("clientId") String clientId) {
        Client client = this.getClient(clientId);
        Client updatedClient;

        if (null == client) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        if (Strings.isNullOrEmpty(client.getEmailAddress())) {
            throw new WebApplicationException(MISSING_EMAIL_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }

        try {
            InttraPrincipal currentUser = (InttraPrincipal) securityContext.getUserPrincipal();

            client.setLastModifiedByDateUtc(new Date());
            client.setLastModifiedBy(currentUser.getId());
            client.setClientSecret(RandomGenerator.generate());
            updatedClient = this.clientService.resetPassword(client, cryptoLib.hash(client.getClientSecret()));
        } catch (Exception e) {
            log.error(SECRET_UPDATE_ERROR_MESSAGE, e);
            throw new WebApplicationException(SECRET_UPDATE_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }

        try {
            sendClientPwdResetEmail(client);
        } catch (TemplateException | IOException e) {
            log.error(EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, e);
            throw new WebApplicationException(EMAIL_COMMUNICATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }

        return updatedClient;
    }

    /**
     * get client for a client id
     */
    @GET
    @Timed
    @Path("/{clientId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client getClient(@PathParam("clientId") String clientId) {
        Client client = persistenceLayer.getClient(clientId);
        if (client == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        this.enrichClientWithEntitlementsAndRoles(client);

        return client;
    }

    /**
     * get client details based off inttra company id
     */
    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<Client> getClientDetailsByInttraCompanyId(@QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                                          @QueryParam("includeInactive") boolean includeInactive) {
        if (inttraCompanyId == null || inttraCompanyId.equals(0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        // Get all clients based off inttra company id. Non-inttra companies should only have one; inttra multiple
        List<Client> clients = persistenceLayer.getClientbyCompanyId(inttraCompanyId, Status.ACTIVE);

        // Get all inactive clients if requested
        if (includeInactive) {
            List<Client> inactiveClients = persistenceLayer.getClientbyCompanyId(inttraCompanyId, Status.INACTIVE);
            clients.addAll(inactiveClients);
        }

        // For each client, add associated entitlements and roles
        for (Client client: clients) {
            this.enrichClientWithEntitlementsAndRoles(client);
        }

        return clients;
    }

    /**
     * enriches client with entitlements and roles
     */
    private void enrichClientWithEntitlementsAndRoles(Client client) {
        List<Entitlement> entitlements = entitlementsService.getEntitlements(client.getNetworkParticipantId());
        if (entitlements != null) {
            client.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<ClientRole> clientRoles = persistenceLayer.getClientRoles(client.getClientId());
        if (clientRoles != null) {
            client.setRoles(clientRoles.stream().map(ClientRole::getRole).collect(Collectors.toSet()));
        }
    }

    @POST
    @Timed
    @Deprecated
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client addClient(Client client) {
        try {
            String clientSecret = client.getClientSecret();
            client.setClientSecret(cryptoLib.hash(client.getClientSecret()));
            Client createdClient = persistenceLayer.createClientForCompanyId(client);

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

            createdClient.setClientSecret(clientSecret);
            log.info("Client Created: " + createdClient);
            return createdClient;
        } catch (PersistenceException pe) {
            log.error("Persistence Exception", pe);
            throw new WebApplicationException(CLIENT_CREATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @PUT
    @Path("/{clientId}/deactivate")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client deactivateClient(@Context SecurityContext securityContext, @PathParam("clientId") String clientId) {
        return this.updateClientStatus((InttraPrincipal) securityContext.getUserPrincipal(), clientId, Status.INACTIVE);
    }

    @PUT
    @Path("/{clientId}/activate")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client activateClient(@Context SecurityContext securityContext, @PathParam("clientId") String clientId) {
        return this.updateClientStatus((InttraPrincipal) securityContext.getUserPrincipal(), clientId, Status.ACTIVE);
    }

    private Client updateClientStatus(InttraPrincipal currentUser, String clientId, String status) {
        Client existingClient = persistenceLayer.getClient(clientId);
        if (existingClient == null) {
            existingClient = persistenceLayer.getClient(clientId, Status.INACTIVE);
            if (existingClient == null) {
                throw new WebApplicationException(CLIENT_DOES_NOT_EXIST_ERROR_MESSAGE, Response.Status.NOT_FOUND);
            }
        }

        existingClient.setLastModifiedByDateUtc(new Date());
        existingClient.setLastModifiedBy(currentUser.getId());
        existingClient.setStatus(status);

        return persistenceLayer.updateClient(existingClient);
    }

    @PUT
    @Path("/{clientId}")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public Client updateClient(@Context SecurityContext securityContext,
                               Client client,
                               @PathParam("clientId") String clientId) {
        // Validate client
        Client existingClient = persistenceLayer.getClient(clientId);
        if (existingClient == null || !clientId.equals(client.getClientId())) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        InttraPrincipal currentUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return this.clientService.updateClient(currentUser, client, existingClient);
    }

    @DELETE
    @Path("/{clientId}")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteClient(@PathParam("clientId") String clientId) {
        persistenceLayer.delete(clientId);
    }

    @GET
    @Timed
    @Path("/{clientId}/roles")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<ClientRole> getClientRoles(@PathParam("clientId") String clientId) {
        return persistenceLayer.getClientRoles(clientId);
    }

    @POST
    @Timed
    @Path("/{clientId}/roles")
    @RolesAllowed({"NETWORK_ADMIN"})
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
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteClientRoles(String clientId) {
        persistenceLayer.deleteClientRoles(clientId);
    }


    private void validateClientBeforeCreate(Client client) {
        if (client.getCompanyId() == null || client.getCompanyId() == 0) {
            throwError(client, MISSING_COMPANY_ID_ERROR_MESSAGE);
        }

        if (Strings.isNullOrEmpty(client.getEmailAddress())) {
            throwError(client, MISSING_EMAIL_ERROR_MESSAGE);
        }

        if (!emailValidator.validate(client.getEmailAddress())) {
            throwError(client, EMAIL_ADDRESS_IS_INVALID);
        }

        if (client.getRoles() == null || client.getRoles().size() == 0) {
            throwError(client, ROLES_MISSING_ERROR_MESSAGE);
        }

        List<Client> existingClients = persistenceLayer.getClientbyCompanyId(client.getCompanyId(), Status.ACTIVE);
        if (!INTTRA_COMPANY_ID.equals(client.getCompanyId()) && existingClients != null && existingClients.size() > 0) {
            throwError(client, CLIENT_ALREADY_EXISTS_ERROR_MESSAGE);
        }

    }

    private void throwError(Client client, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("Client Creation Failed: " + client, wae);
        throw wae;
    }

    private void sendClientSetupEmail(Client client) throws IOException, TemplateException {
        String message = templateEngine.prepareCustomerCommEmailMessage(client);
        emailClient.sendClientSetupMail(client.getEmailAddress(), message);
    }

    private void sendClientPwdResetEmail(Client client) throws IOException, TemplateException {
        String message = templateEngine.prepareClientPwdResetEmail(client);
        emailClient.sendClientSetupMail(client.getEmailAddress(), message);
    }
}
