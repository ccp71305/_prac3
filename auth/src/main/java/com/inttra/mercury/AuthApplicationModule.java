package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.security.Encryptor;
import io.dropwizard.setup.Environment;

public class AuthApplicationModule extends AbstractModule {

    private AuthServiceConfig config;
    private Environment environment;

    public AuthApplicationModule(AuthServiceConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }
    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        bind(EnvironmentConfig.class).toInstance(config.getEnvironmentConfig());
        Encryptor encryptor = new Encryptor(config.getTextEncryptionConfig().getPassword(), config.getTextEncryptionConfig().getSalt());
        bind(Encryptor.class).toInstance(encryptor);
    }
}
