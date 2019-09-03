package com.inttra.mercury.sso.services.sp;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SSOConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.saml.key.KeyManager;

@Slf4j
public class SSOSpService {
    private SSOConfig serviceConfig;
    private KeyManager keyManager;

    @Inject
    public SSOSpService(SSOConfig serviceConfig, KeyManager keyManager) {
        this.serviceConfig = serviceConfig;
        this.keyManager = keyManager;
    }
}
