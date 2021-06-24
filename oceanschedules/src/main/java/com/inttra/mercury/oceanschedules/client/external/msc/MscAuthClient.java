package com.inttra.mercury.oceanschedules.client.external.msc;

import com.inttra.mercury.oceanschedules.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.config.MscAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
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
            } else {
                log.error("Error in retrieving MSC Auth token", response.getStatusInfo());
            }
        } catch (Exception e) {
            log.error("Could not retrieve MSC Auth token", e);
        }
        return token;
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
