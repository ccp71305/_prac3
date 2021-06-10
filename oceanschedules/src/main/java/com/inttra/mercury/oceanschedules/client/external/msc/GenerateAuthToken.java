package com.inttra.mercury.oceanschedules.client.external.msc;


import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.*;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

@Slf4j
public class GenerateAuthToken {

    public static final String C_TOKEN_URL = "https://login.microsoftonline.com/088e9b00-ffd0-458e-bfa1-acf4c596d3cb/oauth2/v2.0/token";
    public static final String C_PAYLOAD_AUD = "https://login.microsoftonline.com/088e9b00-ffd0-458e-bfa1-acf4c596d3cb/oauth2/token";
    public static final String C_CLIENT_ID = "d16af060-9c8a-4fa8-afc0-f16e156d95a5";
    public static final String C_SCOPE = "5d0bd63c-dcc1-43ea-af52-3678689a378d" + "/.default";
    public static final String CLIENT_ASSERTION_TYPE = "urn:ietf:params:oauth:client-assertion-type:jwt-bearer";
    public static final String C_PUBLIC_CERTIFICATE_HASH_KEY = "EHM8YEtvJh0gqkWEGbvB5p_c7rM";
    public static final String C_PRIVATE_CERTIFICATE = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDAo8XsIlfXbEWY5jLfdUH6/JviArthDMo3YmUHErNxbKUcOGMTFzOuyhE6DvmJ3+o2JDZCooRtoRM2N1g9gBoKcbVLaPkiOJnrviZfdfOALYNNgHwsQT5i7/CDz9HsVzFotOWojPEt0MsQZKtWsvZWubaKfjsHyFWu09zWxK4Sa/ExrnplB8EzU5pOYuYhu7jy+L2VD9y+izB/cwLdqL663LXqmRVSLs7T1mTBnnBc5daP7Z5oFHRqI5kCFAhBszbyVkVSYZpJjgSf" +
            "6jhil4Yn22jQUKRPGJa3xsEooGb0G5uAAc/m642cErqee/UeH8Og5VI3xBNZlVE5BEiJivxdAgMBAAECggEAd5SyRfTDpnwVb+Zl6gS14oFwmomrm4D+/gZcRFm9fkk87RmrlqwubvAMZYfqK0YN83HjJNYRcqQsctlEM1kT0SvoqFkPXcjY81fkJhnn/8dA" +
            "3JlHe4k8mtnq6UfWPemaSC8S6OAkzpXvl8uF+Jm7BPbfc3UMW7ZmSdJGIiOREulNha3MXo+5kGcyoOmwOlJ6hyJHOzFRQKVqbrMBwfbMnGHkFHo3iqOBchBqmB0/rXDVrEz4DPpRfAudayYixPULxY2Ke0RMYMhio/+LhrX25fXGG78ulUEKbDe4D8tV+DAu" +
            "bod2nA2jjcTw9JOY5ve1W7WWoTDXfhPvzP694gfv2QKBgQDI3xvNDK6W+KVwqwuXZRPSRfd6ZAJ7BQJsbZBdkuUeG4VHoJA6WCRB9K2MilMqWKwW921HgM3gWKo/90Bn+I5+RfAfCNtpsQf5AwtJ835jG4XL8LaEB+12kl3OlD72Ch8Cz4DT4wZV0NLU0rBe" +
            "zueVc8mC2dG73pyIFNVjsa3gfwKBgQD1glBQXJ054noXHJMLGlMezygcgeKM/l9NgH1RTa40FA438Ws11osyqYI/TMDPXpK1LjAxfMAZrDrgjqlnDY16Uk3o6mYPvbVu3x6KhEhcH5+nAfowQjzCgLDr/OgEuFyH+/EGdtLonDb7i/Vi+FA0Mhldx1cb3ro5" +
            "b2ceuzU1IwKBgHpxrdOvUFmM1eQ5D4bIwW1i4vlDL1Pn+NM5ck/n9CwHIJZJ5MD765Yc3RGXXByrErOpPX7hoB2KTrVRNXxrQgjs/vMcBguGM1LyLRZ2C+vD4iov4EHZR0II9I+xRDPcdYzUCjae48S511qN157jRr2OaB6QQk3f49D7yhvMOi5nAoGBAOnU" +
            "ItBXVTwzc1sd0QLrIK2gWjDEmFT3VSfIsBLGrJtXWq93lUfivhMTlUTawmz/QzWi9y27Bm+tNSp5Vekb5FrTlva2gVyOsAYYJcuB8DUlvXZgELzz6VDLJzasWwNb4G13zPj+JSR83HU6uQ15OVJtQPGrkVCvEqjvbMS9QxEHAoGBAL/HjTXKXzBJgAPpChS4" +
            "zbTgFatcIf3TGj+o2LeG4vavik/t02eaoRQNcrL1ELxXy3TYcuVtqjLr/yQtUvv/wrXTE/yg2BGEKA/B9svOXpQLfPwo+XkdK9nzZFagMZUAxEXN7VmB3uo0gAPKCqMycx7tlGXBTtvFg7Um5YMfN7ov";



    public String getAuthToken() {
        try {
            HttpResponse response;
            try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
                HttpPost httppost = new HttpPost(C_TOKEN_URL);

                String jwt = createJWT();

                // Request parameters and other properties.
                List<NameValuePair> params = new ArrayList<>(5);
                params.add(new BasicNameValuePair("scope", C_SCOPE));
                params.add(new BasicNameValuePair("client_id", C_CLIENT_ID));
                params.add(new BasicNameValuePair("client_assertion_type", CLIENT_ASSERTION_TYPE));
                params.add(new BasicNameValuePair("client_assertion", jwt));
                params.add(new BasicNameValuePair("grant_type", "client_credentials"));

                httppost.setHeader("Accept", "application/json");
                httppost.setHeader("Content-Type", "application/x-www-form-urlencoded");
                httppost.setHeader("'Host", "login.microsoftonline.com");

                httppost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));

                response = httpclient.execute(httppost);
            }

            HttpEntity entity = response.getEntity();
            if (entity != null) {
                Reader jr = new InputStreamReader(entity.getContent(), StandardCharsets.UTF_8);
                JsonObject token = new Gson().fromJson(jr, JsonObject.class);
                return token.get("access_token").getAsString();
            }
        } catch (NoSuchAlgorithmException | IOException | InvalidKeySpecException e) {
           log.warn("Get token from MSC API failed", e.getMessage());
        }

        return null;
    }


    private String createJWT() throws NoSuchAlgorithmException, InvalidKeySpecException {
        String jti = UUID.randomUUID().toString();
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.RS256;

        long nowMillis = System.currentTimeMillis();
        Date nbf = new Date(nowMillis);

        long expirationTimeSeconds = (nowMillis/1000) + 120;
        Date exp = new Date(expirationTimeSeconds * 1000);

        byte [] encoded = Base64.getDecoder().decode(C_PRIVATE_CERTIFICATE);

        // PKCS8 decode the encoded RSA private key
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = kf.generatePrivate(keySpec);

        Map<String, Object> header = new HashMap<>();
        header.put("x5t", C_PUBLIC_CERTIFICATE_HASH_KEY);
        header.put("typ", "JWT");
        header.put("alg", "RS256");

        JwtBuilder builder = Jwts.builder().setId(jti)
                .setHeader(header)
                .setSubject(C_CLIENT_ID)
                .setIssuer(C_CLIENT_ID)
                .setAudience(C_PAYLOAD_AUD)
                .setExpiration(exp)
                .setNotBefore(nbf)
                .signWith(privateKey, signatureAlgorithm);

        //Builds the JWT and serializes it to a compact, URL-safe string
        return builder.compact();
    }

}
