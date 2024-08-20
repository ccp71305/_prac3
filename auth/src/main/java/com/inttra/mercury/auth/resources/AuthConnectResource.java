package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientConnectRequest;
import com.inttra.mercury.auth.model.ConnectResponse;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.users.providers.inttra.UserService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/connect")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AuthConnectResource {

    private ClientService clientService;
    private TokenService tokenService;
    private UserService userService;

    @Inject
    public AuthConnectResource(ClientService clientService, UserService userService, TokenService tokenService) {
        this.clientService = clientService;
        this.tokenService = tokenService;
        this.userService = userService;
    }


    @POST
    @Timed
    @Path("/validate")
    public void verifyClientRedirect(ClientConnectRequest clientConnectRequest) {
        Client client = clientService.getClient(clientConnectRequest.getClient_id());
        if (!client.getCallbackUrl().equals(clientConnectRequest.getCallbackUrl()) ||
                !clientConnectRequest.getOrigin().contains(client.getDomain())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
        //TODO: store CSRF state token
    }

    @GET
    @Timed
    public ConnectResponse connect(@HeaderParam("Authorization") String access_token, @QueryParam("client_id") String client_id) {
        Client client = clientService.getClient(client_id);
        Token token = tokenService.validateToken(access_token);
        Token ott = tokenService.generateOneTimeToken(userService.getUserById(token.getUserId()), 43200);
        //TODO: fetch CSRF state token and share
        return ConnectResponse.builder().client_name(client.getClientName()).client_id(client_id).callbackUrl(client.getCallbackUrl()).code(ott.getAccessToken()).build();
    }
}
