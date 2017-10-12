package com.inttra.mercury.auth.providers.inttra;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import com.inttra.mercury.auth.persistence.ClientDao;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public class ClientService {
    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String SESSION_KEY = "session_key";
    public static final String PASSWORD = "password";

    private final ClientDao clientDao;

    @Inject
    public ClientService(ClientDao clientDao) {
        this.clientDao = clientDao;
    }

    public Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if ((grantType.equals(CLIENT_CREDENTIALS))
              && (!Strings.isNullOrEmpty(client.getClientSecret()))
              && !client.getClientSecret().equals(clientSecret)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            return client;
        }
    }

    public Client getClient(String clientId) {
        Client client = clientDao.getClient(clientId);
        List<ClientRole> clientRoles = clientDao.getClientRoles(clientId);
        if (clientRoles != null) {
            client.setRoles(clientRoles.stream().map(ClientRole::getRole).collect(Collectors.toSet()));
        }
        return clientDao.getClient(clientId);
    }
}
