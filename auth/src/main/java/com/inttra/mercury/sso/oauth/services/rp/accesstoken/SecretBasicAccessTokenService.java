package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.nimbusds.jose.util.Base64;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.UriUtils;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class SecretBasicAccessTokenService extends AccessTokenService{

    @Inject
    public SecretBasicAccessTokenService(Client jerseyClient) {
        super(jerseyClient);
    }

    /**
     * Validate the ClientAuthenticationMethodType
     *
     * @param clientInfo
     */
    @Override
    protected void validateAuthenticationMethodType(OAuthClientInfo clientInfo) {
        if(!ClientAuthenticationMethodType.SECRET_BASIC.equals(clientInfo.getAuthenticationMethodType())) {
            throw new IllegalStateException(String.format("Invalid Authentication Method: Configured: %s, Found: %s",
                    clientInfo.getAuthenticationMethodType(), ClientAuthenticationMethodType.SECRET_BASIC));
        }
    }

    /**
     * Get headers if required.
     *
     * @param clientInfo
     * @return
     */
    @Override
    protected Map<String, String> getHeaders(OAuthClientInfo clientInfo) {
        Map<String, String> headers = new HashMap<>();
        try {
            String basicAuthValue = String.format("Basic %s", Base64.encode(String.format("%s:%s",
                    UriUtils.encodePathSegment(clientInfo.getClientId(), "UTF-8"),
                    UriUtils.encodePathSegment(clientInfo.getClientSecret(), "UTF-8"))));
            headers.put("Authorization", basicAuthValue);
            headers.put(KEY_CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED.toLowerCase());

        } catch (UnsupportedEncodingException e) {
            log.error("Error while building header parameters", e);
            throw new RuntimeException(e);
        }
        return headers;
    }

    /**
     * Build form parameters
     *
     * @param authorizationCode
     * @param clientInfo
     * @return
     */
    @Override
    protected MultivaluedMap<String, String> getTokenRequestParameters(String authorizationCode, OAuthClientInfo clientInfo) {
        MultivaluedMap<String, String> requestParameters = new MultivaluedHashMap<>();
        requestParameters.add(KEY_GRANT_TYPE, VALUE_AUTHORIZATION_CODE);
        requestParameters.add(KEY_CODE, authorizationCode);
        requestParameters.add(KEY_REDIRECT_URI, clientInfo.getRedirectUri());
        return requestParameters;
    }
}
