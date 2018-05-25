package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class BlacklistService {

    private static final String BLACKLIST_SERVICE_ENDPOINT = "network/blacklist-email/add";
    private static final String AUTH_ENDPOINT = "auth";

    private final String NETWORK_SERVICE_URI = System.getenv("NETWORK_SERVICE_URI");
    private final String CLIENT_ID = System.getenv("CLIENT_ID");;
    private final String CLIENT_SECRET = System.getenv("CLIENT_SECRET");

    private Token token;
    private static final ObjectMapper om = new ObjectMapper();

    public BlacklistEmail addToBlacklist(BlacklistEmail blacklistEmail) {
        System.out.println("Adding to Service");
        final Token token = getToken();
        System.out.println("Token received");
        final Invocation.Builder request = ClientBuilder.newClient().target(NETWORK_SERVICE_URI + "/" + BLACKLIST_SERVICE_ENDPOINT)
            .request(MediaType.APPLICATION_JSON_TYPE)
            .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        String requestMessage =  "";
        try {
            requestMessage = om.writeValueAsString(blacklistEmail);
            String responseMessage = request.post(Entity.entity(requestMessage,MediaType.APPLICATION_JSON), String.class);
            System.out.println(responseMessage);
            return om.readValue(responseMessage, BlacklistEmail.class);
        }
        catch (JsonProcessingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    private synchronized Token getToken(){
        if (token == null || !token.isValid()) {
            token = generateNewToken();
        }
        System.out.println(token);
        return token;
    }

    private Token generateNewToken() {
        final long start = System.currentTimeMillis();
        final String uri = NETWORK_SERVICE_URI + "/" + AUTH_ENDPOINT;
        final WebTarget target = ClientBuilder.newClient().target(uri);
        final Invocation.Builder invocation = target.request()
            .header("grant_type", "client_credentials")
            .header("client_id", CLIENT_ID)
            .header("client_secret", CLIENT_SECRET);
        try {
            Response response = invocation.get();
            return om.readValue(response.readEntity(String.class),Token.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
