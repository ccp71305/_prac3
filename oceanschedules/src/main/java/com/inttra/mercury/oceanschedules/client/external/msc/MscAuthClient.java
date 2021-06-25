package com.inttra.mercury.oceanschedules.client.external.msc;

import com.inttra.mercury.oceanschedules.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.config.MscAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.*;
import javax.ws.rs.core.*;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;


@Singleton
@Slf4j
public class MscAuthClient {
    private final MscAuthServiceDefinition definition;
    private final Client client;
    private MscToken token;
    private static final int retries = 2;


    @Inject
    public MscAuthClient(Client client, OceanSchedulesConfig osConfig) {
        this.client = client;
        this.definition = osConfig.getMscAuthServiceDefinitions();
        this.token = null;
    }


    public synchronized MscToken getToken() {
        if (token == null || token.isInValid()) {
            token = newToken();
        }
        return token;
    }


    private MscToken newToken() {
        for(int i = 0; i < retries; i++) {
            try {
                String jwt = createJWT();
                WebTarget target = client.target(definition.getTokenUrl());

                MultivaluedMap<String, String> form = new MultivaluedHashMap<>();
                form.add("scope", definition.getScope());
                form.add("client_id", definition.getClientId());
                form.add("client_assertion_type", definition.getClientAssertionType());
                form.add("client_assertion", jwt);
                form.add("grant_type", definition.getGrantType());

                Response response = target.request()
                        .header("Accept", MediaType.APPLICATION_JSON)
                        .header("Content-Type", MediaType.APPLICATION_FORM_URLENCODED)
                        .header("Host", definition.getHost())
                        .post(Entity.form(form));

                if (200 == response.getStatus()) {
                    token = response.readEntity(MscToken.class);
                    log.info("{} request made to {} , with response of {}", HttpMethod.GET, target.getUri().toString(), response.toString());
                    return token;
                } else {
                    log.error("{} request made to MSC Auth API is not successful with %s retry", HttpMethod.GET, i, response.getStatusInfo());
                }
            } catch (Exception e) {
                log.error("{} request made to MSC Auth API resulted in error {}", HttpMethod.GET, e.getMessage());
            }
        }
        throw new CommonClientException(String.format("Error calling MSC Auth API after %s retries.", retries));
    }


    private String createJWT() throws NoSuchAlgorithmException, InvalidKeySpecException {
        String jti = UUID.randomUUID().toString();
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.RS256;

        long nowMillis = System.currentTimeMillis();
        Date nbf = new Date(nowMillis);

        long expirationTimeSeconds = (nowMillis/1000) + definition.getExpirationTime();
        Date exp = new Date(expirationTimeSeconds * 1000);

        byte [] encoded = Base64.getDecoder().decode(definition.getPrivateCertificate());

        // PKCS8 decode the encoded RSA private key
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = kf.generatePrivate(keySpec);

        Map<String, Object> header = new HashMap<>();
        header.put("x5t", definition.getPublicCertificateHashKey());
        header.put("typ", "JWT");
        header.put("alg", "RS256");

        JwtBuilder builder = Jwts.builder().setId(jti)
                .setHeader(header)
                .setSubject(definition.getClientId())
                .setIssuer(definition.getClientId())
                .setAudience(definition.getPayloadAud())
                .setExpiration(exp)
                .setNotBefore(nbf)
                .signWith(privateKey, signatureAlgorithm);

        //Builds the JWT and serializes it to a compact, URL-safe string
        return builder.compact();
    }

}
