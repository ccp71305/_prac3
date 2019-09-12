package com.inttra.mercury.sso.saml.services.common;

import lombok.extern.slf4j.Slf4j;
import org.opensaml.xml.security.CriteriaSet;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.criteria.EntityIDCriteria;
import org.springframework.security.saml.key.KeyManager;

@Slf4j
public class CredentialService {

    private KeyManager keyManager;

    public CredentialService(KeyManager keyManager) {
        this.keyManager = keyManager;
    }

    protected Credential resolveCredential(String entityId) {
        try {
            return keyManager.resolveSingle(new CriteriaSet(new EntityIDCriteria(entityId)));
        } catch (SecurityException e) {
            throw new RuntimeException(String.format("Security exception occured while resolving credential for entityId %s", entityId), e);
        }
    }
}
