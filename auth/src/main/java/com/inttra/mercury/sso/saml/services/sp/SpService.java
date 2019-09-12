package com.inttra.mercury.sso.saml.services.sp;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.saml.key.KeyManager;

@Slf4j
public class SpService {
    private SamlConfig serviceConfig;
    private KeyManager keyManager;

    @Inject
    public SpService(SamlConfig serviceConfig, KeyManager keyManager) {
        this.serviceConfig = serviceConfig;
        this.keyManager = keyManager;
    }
}
