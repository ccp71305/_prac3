package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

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
    protected Map<String, String> getHeaders(OAuthClientInfo clientInfo) { return null; }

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
        requestParameters.add(KEY_CLIENT_ID, clientInfo.getClientId());
        requestParameters.add(KEY_CLIENT_SECRET, clientInfo.getClientSecret());
        requestParameters.add(KEY_REDIRECT_URI, clientInfo.getRedirectUri());
        return requestParameters;
    }
}
