package com.inttra.mercury.authhelper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.authhelper.model.Token;
import lombok.Getter;
import lombok.NonNull;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import java.io.IOException;

public class Authorizer {
    
    private String authServiceEndPoint;
    private String clientId;
    private String clientSecret;
    private ObjectMapper objectMapper = new ObjectMapper();

    @Getter
    private Token token;

    public Authorizer(@NonNull String authServiceEndPoint, @NonNull String clientId, @NonNull String clientSecret) {
        this.authServiceEndPoint = authServiceEndPoint;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }


    private synchronized Token getToken() throws IOException{
        if (token == null || !token.isValid()) {
            token = generateNewToken();
        }
        return token;
    }

    private Token generateNewToken() throws IOException {
        final WebTarget target = ClientBuilder.newClient().target(authServiceEndPoint);
        final Invocation.Builder invocation = target.request()
                .header("grant_type", "client_credentials")
                .header("client_id", clientId)
                .header("client_secret", clientSecret);
        try {
            Response response = invocation.get();
            return objectMapper.readValue(response.readEntity(String.class),Token.class);
        } catch (Exception e) {
            throw e;
        }
    }
}
