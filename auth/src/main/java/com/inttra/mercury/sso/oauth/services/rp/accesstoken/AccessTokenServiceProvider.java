package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AccessTokenServiceProvider {

    private SecretBasicAccessTokenService secretBasicAccessTokenService;
    private SecretPostAccessTokenService secretPostAccessTokenService;

    @Inject
    public AccessTokenServiceProvider(SecretBasicAccessTokenService secretBasicAccessTokenService,
                                      SecretPostAccessTokenService secretPostAccessTokenService) {
        this.secretBasicAccessTokenService = secretBasicAccessTokenService;
        this.secretPostAccessTokenService = secretPostAccessTokenService;
    }

    public AccessTokenService getAccessTokenService(OAuthClientInfo clientInfo) {
        if(clientInfo == null) {
            throw new IllegalArgumentException("ClientInfo cannot be null");
        }

        switch (clientInfo.getAuthenticationMethodType()) {
            case SECRET_BASIC:
                return secretBasicAccessTokenService;
            case SECRET_POST:
                return secretPostAccessTokenService;
            default:
                throw new IllegalArgumentException("Invalid Client Authentication Method type");
        }
    }
}
