package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;
import org.springframework.security.saml.key.JKSKeyManager;
import org.springframework.security.saml.key.KeyManager;

import java.security.KeyStore;
import java.util.Collections;

public class SSOModule extends AbstractModule {

    private SSOConfig ssoConfig;

    private Environment environment;

    public SSOModule(SSOConfig ssoConfig, Environment environment) {
        this.ssoConfig = ssoConfig;
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

        JKSKeyManager keyManager = getNewKeyManager();
        bind(KeyManager.class).toInstance(keyManager);

    }

    private JKSKeyManager getNewKeyManager() {

        // IDP Keys
        IdpConfig idpConfig = ssoConfig.getIdp();

        try {
            KeyStore keyStore = KeyStoreLocator.createKeyStore(ssoConfig.getKeyStorePassPhrase());
            KeyStoreLocator.addPrivateKey(keyStore, idpConfig.getEntityId(), idpConfig.getPrivateKey(), idpConfig.getCertificate(), ssoConfig.getKeyStorePassPhrase());
            return new JKSKeyManager(keyStore, Collections.singletonMap(idpConfig.getEntityId(), ssoConfig.getKeyStorePassPhrase()), idpConfig.getEntityId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
