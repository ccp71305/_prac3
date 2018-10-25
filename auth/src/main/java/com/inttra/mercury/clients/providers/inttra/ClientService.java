package com.inttra.mercury.clients.providers.inttra;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("Duplicates")
public class ClientService {
    public static final String CLIENT_CREDENTIALS = "client_credentials";
    private static final String AUTHORIZATION_CODE = "authorization_code";
    public static final String SESSION_KEY = "session_key";
    public static final String PASSWORD = "password";

    public static final String SUDO_ADMIN_ROLE = "SUDO_ADMIN";
    public static final String SUDO_CLIENT_TYPE = "SUDO_CLIENT";
    public static final String API_CHANNEL = "API";
    public static final String CLIENT_PRINCIPAL_TYPE = "Client";

    private final CryptoLib cryptoLib;

    private final ClientDao clientDao;

    private final RolesDao rolesDao;

    private final EntitlementsService entitlementsService;

    @Inject
    public ClientService(ClientDao clientDao, RolesDao rolesDao, CryptoLib cryptoLib, EntitlementsService entitlementsService) {
        this.clientDao = clientDao;
        this.rolesDao = rolesDao;
        this.cryptoLib = cryptoLib;
        this.entitlementsService = entitlementsService;
    }

    public Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (((grantType.equals(CLIENT_CREDENTIALS) || grantType.equals(AUTHORIZATION_CODE)))
              && (!Strings.isNullOrEmpty(client.getClientSecret()))
              && (!isPasswordValid(clientSecret, client))) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            return client;
        }
    }

    private boolean isPasswordValid(String clientSecret, Client client) {
        boolean result = false;

        // TODO: Remove below validation once clients are migrated
        if(client.getClientSecret().equals(clientSecret)) {
            result = true;
        }

        if(cryptoLib.verifyHash(clientSecret, client.getClientSecret())) {
            result = true;
        }

        return result;
    }

    public Client getClient(String clientId) {
        Client client = clientDao.getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        List<Entitlement> entitlements = entitlementsService.getEntitlements(client.getNetworkParticipantId());
        if (entitlements != null) {
            client.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<ClientRole> clientRoles = clientDao.getClientRoles(clientId);
        if (clientRoles != null) {
            client.setRoles(clientRoles.stream().map(ClientRole::getRole).collect(Collectors.toSet()));
        }

        return client;
    }

    public InttraPrincipal getInttraPrincipalForClient(String clientId, String sudoInttraCompanyId, String sudoModule) {
        Client client = getClient(clientId);
        client.setId(client.getClientId());
        client.setChannel(API_CHANNEL);
        client.setPrincipalType(CLIENT_PRINCIPAL_TYPE);

        if (!Strings.isNullOrEmpty(sudoInttraCompanyId) && !Strings.isNullOrEmpty(sudoModule)) {
            if (client.getRoles().contains(SUDO_ADMIN_ROLE)) {
                List<Entitlement> entitlementsForSUDOCompany = entitlementsService.getEntitlements(sudoInttraCompanyId);
                if (entitlementsForSUDOCompany != null && entitlementsForSUDOCompany.stream().anyMatch(entitlement -> entitlement.getModule().equals(sudoModule))) {
                    int networkParticipantId = entitlementsForSUDOCompany.get(0).getNetworkParticipantId();
                    Set<String> rolesForModule = rolesDao.getRolesForModule(sudoModule);
                    Client sudoClient = Client.builder().companyId(Integer.parseInt(sudoInttraCompanyId))
                            .networkParticipantId(networkParticipantId)
                            .clientType(SUDO_CLIENT_TYPE)
                            .roles(rolesForModule)
                            .build();
                    sudoClient.setId(client.getClientId());
                    sudoClient.setChannel(API_CHANNEL);
                    sudoClient.setPrincipalType(CLIENT_PRINCIPAL_TYPE);
                    return sudoClient;
                } else {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }

        return client;
    }
}
