package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.auth.common.AuthKeyManager;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.xml.security.credential.Credential;

@Slf4j
public class CredentialService {

    private AuthKeyManager keyManager;

    public CredentialService(AuthKeyManager keyManager) {
        this.keyManager = keyManager;
    }

    protected Credential resolveCredential(String entityId) {
        Credential credential = keyManager.getCredential(entityId);
        if(credential == null) {
            throw new RuntimeException(String.format("Security exception occured while resolving credential for entityId %s", entityId));
        }
        return credential;
    }
}
