package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.config.EnvironmentConfig;
//import com.inttra.mercury.security.XSSFilter;
//import com.inttra.mercury.security.XSSInterceptor;
import com.inttra.mercury.security.Encryptor;
import io.dropwizard.core.setup.Environment;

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

        /**
         * Adding XSS Validation implementation
         * XSS Interceptor validates the Post/Put message payloads.
         * XSS Filter validates Headers & Query String parameters.
         *
         * In case the values match XSS patterns, IllegalArgumentException is thrown
         */
//        this.environment.jersey().register(XSSInterceptor.class);
//        this.environment.jersey().register(XSSFilter.class);
    }
}
