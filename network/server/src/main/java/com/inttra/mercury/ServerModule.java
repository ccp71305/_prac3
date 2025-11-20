package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.factory.StorageClientFactory;
import com.inttra.mercury.configurationservice.config.UIServiceConfig;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.configurationservice.service.ConfigurationService;
import com.inttra.mercury.emailservice.service.BlacklistEmailReadOnlyService;
import com.inttra.mercury.emailservice.service.BlacklistEmailService;
import com.inttra.mercury.subscriptions.service.SubscriptionReadOnlyService;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import com.inttra.mercury.user.service.UserReadOnlyService;
import com.inttra.mercury.user.service.UserService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.security.XSSFilter;
import com.inttra.mercury.security.XSSInterceptor;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

/**
 * Module to server configuration
 */
@Slf4j
public class ServerModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;

    public ServerModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        // Generic Binding
        final StorageClient s3StorageClient = StorageClientFactory.createDefaultS3Client();
        bind(StorageClient.class).toInstance(s3StorageClient);
        this.environment.jersey().register(MultiPartFeature.class);
        /**
         * Adding XSS Validation implementation
         * XSS Interceptor validates the Post/Put message payloads.
         * XSS Filter validates Headers & Query String parameters.
         *
         * In case the values match XSS patterns, IllegalArgumentException is thrown
         */
        this.environment.jersey().register(XSSInterceptor.class);
        this.environment.jersey().register(XSSFilter.class);

        // Register Multipart for upload features
        this.environment.jersey().register(MultiPartFeature.class);

        // Add binding to dependency Interfaces # to avoid circular dependencies.
        bind(SubscriptionReadOnlyService.class).to(SubscriptionsService.class);
        bind(UserReadOnlyService.class).to(UserService.class);
        bind(ConfigurationReadOnlyService.class).to(ConfigurationService.class);
        bind(BlacklistEmailReadOnlyService.class).to(BlacklistEmailService.class);


    }

    @Provides
    @Singleton
    protected UIServiceConfig getUIServiceConfig(NetworkServicesConfig networkServicesConfig) {
        return networkServicesConfig.getUiServiceConfig();
    }
}
