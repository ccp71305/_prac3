package com.inttra.mercury.clients.providers.inttra;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

public class ClientService {
    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String SESSION_KEY = "session_key";
    public static final String PASSWORD = "password";

    private final CryptoLib cryptoLib;

    private final ClientDao clientDao;

    private final EntitlementsService entitlementsService;

    @Inject
    public ClientService(ClientDao clientDao, CryptoLib cryptoLib, EntitlementsService entitlementsService) {
        this.clientDao = clientDao;
        this.cryptoLib = cryptoLib;
        this.entitlementsService = entitlementsService;
    }

    public Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if ((grantType.equals(CLIENT_CREDENTIALS))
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
}
