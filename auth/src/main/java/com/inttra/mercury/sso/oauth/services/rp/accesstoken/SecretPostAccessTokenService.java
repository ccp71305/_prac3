package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.Map;

@Slf4j
public class SecretPostAccessTokenService extends AccessTokenService {

    @Inject
    public SecretPostAccessTokenService(Client jerseyClient) {
        super(jerseyClient);
    }

    /**
     * Validate the ClientAuthenticationMethodType
     *
     * @param clientInfo
     */
    @Override
    protected void validateAuthenticationMethodType(OAuthClientInfo clientInfo) {
        if(!ClientAuthenticationMethodType.SECRET_POST.equals(clientInfo.getAuthenticationMethodType())) {
            throw new IllegalStateException(String.format("Invalid Authentication Method: Configured: %s, Found: %s",
                    clientInfo.getAuthenticationMethodType(), ClientAuthenticationMethodType.SECRET_POST));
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
        return null;
    }

    /**
     * Build form parameters
     *
     * @param authorizationCode
     * @param clientInfo
     * @return
     */
    @Override
    protected MultivaluedHashMap<String, Object> getTokenRequestParameters(String authorizationCode, OAuthClientInfo clientInfo) {
        MultivaluedHashMap<String, Object> requestParameters = new MultivaluedHashMap<>(5);
        requestParameters.put(KEY_GRANT_TYPE, Collections.singletonList(VALUE_AUTHORIZATION_CODE));
        requestParameters.put(KEY_CODE, Collections.singletonList(authorizationCode));
        requestParameters.put(KEY_CLIENT_ID, Collections.singletonList(clientInfo.getClientId()));
        requestParameters.put(KEY_CLIENT_SECRET, Collections.singletonList(clientInfo.getClientSecret()));
        requestParameters.put(KEY_REDIRECT_URI, Collections.singletonList(clientInfo.getRedirectUri()));
        return requestParameters;
    }
}
