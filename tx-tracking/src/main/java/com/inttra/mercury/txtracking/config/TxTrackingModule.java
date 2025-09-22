package com.inttra.mercury.txtracking.config;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import com.inttra.mercury.cloudsdk.email.impl.SesEmailServiceImpl;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.aws.impl.SqsMessagingClient;
import com.inttra.mercury.cloudsdk.messaging.factory.MessagingClientFactory;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.factory.StorageClientFactory;
import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.name.Names;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.cloudsdk.aws.module.JestModule;
import com.inttra.mercury.security.XSSFilter;
import com.inttra.mercury.security.XSSInterceptor;
import com.inttra.mercury.txtracking.report.PreviousDayEndDateTimeTokenResolver;
import com.inttra.mercury.txtracking.report.PreviousDayStartDateTimeTokenResolver;
import com.inttra.mercury.txtracking.report.TokenResolver;
import com.inttra.mercury.txtracking.service.ModuleType;
import com.inttra.mercury.txtracking.service.elasticsearch.ContainerEventModuleSearch;
import com.inttra.mercury.txtracking.service.elasticsearch.ModuleSearch;
import io.dropwizard.core.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import java.time.Clock;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TxTrackingModule extends AbstractModule {

    private final TxTrackingConfig config;
    private final Environment environment;

    public TxTrackingModule(TxTrackingConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    // Utility for converting SQS messages to String and vice versa
    public static class StringMessageConverter implements SqsMessagingClient.MessageConverter<String> {
        @Override
        public String fromString(String rawMessage) {
            return rawMessage;
        }
        @Override
        public String toString(String payload) {
            return payload;
        }
    }

    @Override
    protected void configure() {


        /**
         * Adding XSS Validation implementation
         * XSS Interceptor validates the Post/Put message payloads.
         * XSS Filter validates Headers & Query String parameters.
         *
         * In case the values match XSS patterns, IllegalArgumentException is thrown
         */
        this.environment.jersey().register(XSSInterceptor.class);
        this.environment.jersey().register(XSSFilter.class);


        bind(ReprocessConfig.class).toInstance(config.getReprocessConfig());
        bind(TxReportConfig.class).toInstance(config.getTxReportConfig());
        bind(Clock.class).toInstance(Clock.systemUTC());
        StorageClient s3StorageClient = StorageClientFactory.createDefaultS3Client();
        log.info("S3 Storage Client created");
        bind(StorageClient.class).toInstance(s3StorageClient);

        // MessageConverter for String payloads
        SqsMessagingClient.MessageConverter<String> stringMessageConverter = new StringMessageConverter();
        // Queue URL is not exactly needed since clients will pass the queue parameter and MessagingClient<T> implementation does not use this parameter.
        // This is needed now and can be removed once the cloud-sdk-aws library for MessagingClientFactory is updated.
        String queueUrl = config.getReprocessConfig().getBaseSQSUrl();
        MessagingClient<String> sqsMessagingClient = MessagingClientFactory.createDefaultClient(queueUrl, stringMessageConverter);
        log.info("Sqs Messaging Client created");
        bind(new TypeLiteral<MessagingClient<String>>() {}).toInstance(sqsMessagingClient);

        environment.jersey().register(MultiPartFeature.class);

        EmailService emailService = EmailClientFactory.createDefaultSesClient();
        log.info("Ses Email Client created");
        bind(EmailService.class).toInstance(emailService);
        //bind(TemplateEmailSender.class).to(HandlebarsTemplateEmailSender.class);

        if (config.getServiceDefinitions() != null) {
            config.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        MapBinder<ModuleType, ModuleSearch> moduleSearchBinder = MapBinder.newMapBinder(binder(), ModuleType.class, ModuleSearch.class);
        moduleSearchBinder.addBinding(ModuleType.ContainerEvent).to(ContainerEventModuleSearch.class);

        bind(AuthClient.class).asEagerSingleton();
        install(new JestModule(config.getTxTrackingElasticSearch()));
    }

    public static TxTrackingModule generator(TxTrackingConfig bc, Environment environment) {
        return new TxTrackingModule(bc, environment);
    }

    @Provides
    public List<TokenResolver> tokenResolvers(final PreviousDayStartDateTimeTokenResolver yesterdayStartDateTimeTokenResolver,
                                              final PreviousDayEndDateTimeTokenResolver yesterdayEndDateTimeTokenResolver) {
        return ImmutableList.<TokenResolver>builder()
                .add(yesterdayStartDateTimeTokenResolver)
                .add(yesterdayEndDateTimeTokenResolver)
                .build();
    }
}