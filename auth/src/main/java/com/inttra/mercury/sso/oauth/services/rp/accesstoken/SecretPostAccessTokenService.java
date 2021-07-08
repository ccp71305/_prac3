package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import java.util.HashMap;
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
    protected Map<String, String> getTokenRequestParameters(String authorizationCode, OAuthClientInfo clientInfo) {
        Map<String, String> requestParameters = new HashMap<>();
        requestParameters.put("grant_type", "authorization_code");
        requestParameters.put("code", authorizationCode);
        requestParameters.put("client_id", clientInfo.getClientId());
        requestParameters.put("client_secret", clientInfo.getClientSecret());
        requestParameters.put("redirect_uri", clientInfo.getRedirectUri());
        return requestParameters;
    }
}
