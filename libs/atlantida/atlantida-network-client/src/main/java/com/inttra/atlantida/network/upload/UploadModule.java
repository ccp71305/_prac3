package com.inttra.atlantida.network.upload;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.auth.AuthClient;

import javax.ws.rs.client.Client;

public class UploadModule extends AbstractModule {
    private final UploadServiceConfig uploadServiceConfig;

    public UploadModule(UploadServiceConfig uploadServiceConfig) {
        this.uploadServiceConfig = uploadServiceConfig;
    }

    @Override
    protected void configure() {
        bind(UploadClient.class).annotatedWith(Bindings.Retryer.class).to(RetryerUploadClient.class);
        bind(UploadClient.class).to(Key.get(UploadClient.class, Bindings.Retryer.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    UploadClient createRawUploadClient(Client jerseyClient, AuthClient authClient) {
        return new UploadServiceClient(jerseyClient, uploadServiceConfig, authClient);
    }
}
