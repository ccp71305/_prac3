package com.inttra.mercury.providers.ebl.wavebl.client;

import com.amazonaws.util.IOUtils;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.inject.Inject;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.providers.ebl.wavebl.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.client.dto.WaveBLResponse;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class WaveBlClient {

    private static final String PRIVATE_KEY =
        "MIIEpAIBAAKCAQEA2g0HhmBfeYINRNOK+g9RdjgDcJVCUSVvuUyyarfTbhjTrT36mL3bbz2/DivcPB+VyowfiaBPOzhNi+CC9rCvHs/LvDIaVEGePFguMkEahVUE8N2bbeAXXg8vqGd/LomL8Rr0IXI6c2HLqR04Xa01a/A+9Lv/tyPkEPzJnwLNPUq3pqU0IeaG9S4O2T7JntKfD+QrIoIqvOyUZs8sPSgBfr36DgY2U0qQv8i2jgfPu3zKa+szW1WkoF+K9x4HnPpqpRm5jl1fZbaqF57/ZPlJoFHJM6O4TNy4cOWzDVK9bN9qsX1kU8mX9MJ0mLlyVqLCAL8/x0AiizzGulmxveQiSwIDAQABAoIBAEgQBEuhsAv9Mhtr+kM4KsjyLBjaC0e8IpdPxKtGQ2bgZ5yaniY6oLm741dwoWFxYtTEyGt4gpbkvaQbt8yFieqZ7BAvUspDwWLaFbJgF7624WIlKwf+Blr8k9iJE9wycwBk0wf2s2CMkn06ffVfmAcrJ/ND6ngBMY93q76Uc3XsjmaIvm3fz9SxWzDasHI5AS/4HEXoL9wxu50ItufKJhS8JBG7f52tGHugm/23QBsrRVnRdM7VmQzISINa2nKN1k90xeSkpCQ7MeJjtDsc9wsNxci4DYadPt1PwpB5WFj31iuWls1zeUM7SRPsYHhTc1lNn3m0aEG61fLFCYmyQykCgYEA6cuw/qeycrK9HaGiIb0SxMbx8gRcBTe21oehhBLlSfSlh+XgDYqheSB/Oae7TP1UGYSVt3IdFopyyf3pKUZ97/hzzNXz9RIb+DfiPXNgBcuHdgz1NsGuBK/dj9nOV+pTm638f3Md6J1Se2JVQc4k32NwEBh1p19ZAXoaOzZ7FeUCgYEA7sKIc0lQmm3mRsbOsj+mislu5J6WOPJ8lCC5zV37fmevpOZUvHGQxw0vLppa9NH/4jzKqun8ATcuX18rakncDcb7LNMkLcnLxK8OsgBV2ysxjAhp5wG8QmvjWDudWYh0J/NuhZZ52F7ppvs0lmjXAjMEK4rEK4GFelHP2+iU1G8CgYAHNa3WnItHODXWxRY/3hnHEa+CXBoOWyJ7SSF09jQ17KJyJ2eaY00JdDQYLhD7ldBTHSCU0KMO/+P8UKUxDahyjwHbLjngs9dC9041wOoUI6ugu1OQhbZ9FINLnVbcpTBA28Oulnk0pC1X+rdQWTAP53wcMvTl3W3cOsy2SL7Q9QKBgQCyeD8+zeKuTNAAv8LpgqKew4tc4R4xWzC8GOpKFKJVDnRAsttMMSejYruN/ltW/VJkbkSgFV8GGZVUPPNa8/LFaaN/EiTNBTaHwsMdUxraRSM4JWHkB2wNyk+aOJWZw2HwKwrGWICjt+63nrbkZ2Gwhynq0kNosdxwXo8dNnFpiQKBgQCyFAwZOj1oPcaWUbgzAijtENMMoGlPjZioCjlKO+fY3HkLVpVjX+vptInnQkCGhKGZmmR4gRK9Y+JUL96h0C8Pr1oXdEIgnwg90n2JVJJbfgkZ3hJpIhDi9CXoaUMZJzW1P8cJD56aFLAXQUVUaG44B6e3vUgUKt60Thb53q6vAg==";
    private final Client jerseyClient;
    private final String waveBlRegistrationUrl;

    @Inject
    public WaveBlClient(Client jerseyClient, ServiceDefinition serviceDefinition) {
        this.jerseyClient = jerseyClient;
        this.waveBlRegistrationUrl = serviceDefinition.getUri();
    }

    public Optional<WaveBLResponse> registerWaveBlBusinessUnit(WaveBLRegistrationFormRequestDto payload, String invitationCode) {
        Invocation.Builder request = jerseyClient.target(waveBlRegistrationUrl)
                .request();
        Form form = new Form();
        String jwtToken = generateJwtToken(payload);
        form.param("JWT", jwtToken);
        form.param("invitationCode", invitationCode);

        WaveBLResponse result = null;
        try {
            result = request.post(Entity.entity(form, MediaType.APPLICATION_FORM_URLENCODED), WaveBLResponse.class);
        } catch (WebApplicationException e) {
            Response response = e.getResponse();
            if (response != null && response.getEntity() != null) {
                if (response.getEntity() instanceof InputStream) {
                    try {
                        result = JsonSupport.fromJson(IOUtils.toString((InputStream) response.getEntity()), WaveBLResponse.class);
                    } catch (IOException ee) {
                        log.warn("Could not read response.getEntity() as an InputStream: {}", response.getEntity());
                    }
                } else {
                    result = JsonSupport.fromJson(response.readEntity(String.class), WaveBLResponse.class);
                }
            }
        }
        return Optional.ofNullable(result);
    }

    private String generateJwtToken(WaveBLRegistrationFormRequestDto payload) {
        Map<String, Object> jwtHeader = new HashMap<>();
        jwtHeader.put("alg", "RS512");
        jwtHeader.put("typ", "JWT");
        String json = JsonSupport.toJsonString(payload);
        log.info("JSON: {}", json);

        try {
            RSAPrivateKey rsaPrivateKey = getPrivateKey();
            JWTCreator.Builder jwtBuilder = JWT.create();
            String jwtToken = jwtBuilder
                    .withHeader(jwtHeader)
                    .withPayload(JsonSupport.fromJson(json, HashMap.class))
                    .sign(Algorithm.RSA512(rsaPrivateKey));
            log.info("JWT Token : {}", jwtToken);
            return jwtToken;
        } catch (Exception e) {
            throw new RuntimeException("Error when generate token", e);
        }
    }

    private RSAPrivateKey getPrivateKey() throws GeneralSecurityException {
        byte[] decodedBase64 = Base64.decodeBase64(PRIVATE_KEY);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodedBase64);
        return (RSAPrivateKey) kf.generatePrivate(keySpec);
    }

}
