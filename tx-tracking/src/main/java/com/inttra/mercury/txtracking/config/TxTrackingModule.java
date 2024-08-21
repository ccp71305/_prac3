package com.inttra.mercury.txtracking.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.name.Names;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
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

public class TxTrackingModule extends AbstractModule {

    private final TxTrackingConfig config;
    private final Environment environment;

    public TxTrackingModule(TxTrackingConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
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
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().build());
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().build());
        environment.jersey().register(MultiPartFeature.class);


        AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClientBuilder.defaultClient();
        bind(AmazonSimpleEmailService.class).toInstance(amazonSimpleEmailService);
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