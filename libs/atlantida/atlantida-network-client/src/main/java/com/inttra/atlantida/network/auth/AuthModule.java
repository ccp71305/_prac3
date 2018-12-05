package com.inttra.atlantida.network.auth;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;

import javax.ws.rs.client.Client;

public class AuthModule extends AbstractModule {
    private final AuthServiceConfig authServiceConfig;

    public AuthModule(AuthServiceConfig authServiceConfig) {
        this.authServiceConfig = authServiceConfig;
    }

    @Override
    protected void configure() {
        bind(AuthClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerAuthClient.class);
        bind(AuthClient.class).to(Key.get(AuthClient.class, Bindings.Retryer.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    AuthClient createRawAuthClient(Client jerseyClient) {
        return new SimpleAuthClient(jerseyClient, authServiceConfig);
    }
}
