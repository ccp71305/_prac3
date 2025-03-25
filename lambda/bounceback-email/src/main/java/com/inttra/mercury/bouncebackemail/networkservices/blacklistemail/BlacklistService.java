package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.Token;
import java.io.IOException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class BlacklistService {

    private static final String BLACKLIST_SERVICE_ENDPOINT = "network/blacklist-email/add";
    private static final String AUTH_ENDPOINT = "auth";

    private final String NETWORK_SERVICE_URI = System.getenv("NETWORK_SERVICE_URI");
    private final String CLIENT_ID = "blacklist_client";
    private final String CLIENT_SECRET_PATH  = System.getenv("CLIENT_SECRET_PATH");
    private String clientSecretValue;

    private Token token;
    private static final ObjectMapper om = new ObjectMapper();
    private LambdaLogger logger;

    public BlacklistService(LambdaLogger logger) throws Exception {
        this.logger = logger;
        if(StringUtils.isNullOrEmpty(NETWORK_SERVICE_URI)) {
            throw  new Exception("NETWORK_SERVICE_URI cannot be empty.");
        }


        if(StringUtils.isNullOrEmpty(CLIENT_ID)) {
            throw  new Exception("CLIENT_ID cannot be empty.");
        }

        if(StringUtils.isNullOrEmpty(CLIENT_SECRET_PATH)) {
            throw  new Exception("CLIENT_SECRET_PATH cannot be empty.");
        }

        clientSecretValue =  SSMParameterLookUp.getClientSecretFromSSM();

        if(StringUtils.isNullOrEmpty(clientSecretValue)) {
            throw  new Exception("client secret value cannot be empty.");
        }
    }

    public BlacklistEmail addToBlacklist(BlacklistEmail blacklistEmail) throws Exception {
        final Token token = getToken();
        final Invocation.Builder request = ClientBuilder.newClient().target(NETWORK_SERVICE_URI + "/" + BLACKLIST_SERVICE_ENDPOINT)
            .request(MediaType.APPLICATION_JSON_TYPE)
            .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        String requestMessage =  "";
        try {
            requestMessage = om.writeValueAsString(blacklistEmail);
            logger.log("Request message : " +  requestMessage);
            String responseMessage = request.post(Entity.entity(requestMessage,MediaType.APPLICATION_JSON), String.class);
            logger.log("Response Message : " + responseMessage);
            return om.readValue(responseMessage, BlacklistEmail.class);
        }
        catch (JsonProcessingException e) {
            throw e;
        } catch (IOException e) {
            throw e;
        }

    }

    private synchronized Token getToken(){
        if (token == null || !token.isValid()) {
            token = generateNewToken();
        }
        return token;
    }

    private Token generateNewToken() {
        final long start = System.currentTimeMillis();
        final String uri = NETWORK_SERVICE_URI + "/" + AUTH_ENDPOINT;
        final WebTarget target = ClientBuilder.newClient().target(uri);
        final Invocation.Builder invocation = target.request()
            .header("grant_type", "client_credentials")
            .header("client_id", CLIENT_ID)
            .header("client_secret", clientSecretValue);
        try {
            Response response = invocation.get();
            return om.readValue(response.readEntity(String.class),Token.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String JsonToString(Object object) {
        try {
            return om.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }
}
