package com.inttra.mercury.partnerintegration;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.NonNull;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import java.io.IOException;

public class Authorizer {
    
    private String authServiceEndPoint;
    private String clientId;
    private String clientSecret;
    private ObjectMapper objectMapper = new ObjectMapper();
    
    private Token token;
    
    public Authorizer(@NonNull String authServiceEndPoint, @NonNull String clientId, @NonNull String clientSecret) {
        this.authServiceEndPoint = authServiceEndPoint;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }
    
    
    public synchronized Token getToken() throws IOException{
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
        Response response = null;
        try {
            response = invocation.get();
            return objectMapper.readValue(response.readEntity(String.class),Token.class);
        } catch (Exception e) {
            if (response != null) response.close();
            throw e;
        }
    }
}
