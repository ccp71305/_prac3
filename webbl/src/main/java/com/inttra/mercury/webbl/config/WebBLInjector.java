package com.inttra.mercury.webbl.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.cloudsdk.aws.module.JestModule;
import com.inttra.mercury.webbl.common.listener.SQSListener;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.zip.WebBLZipInboundProcessorTask;
import com.inttra.mercury.webbl.networkservices.auth.AuthClient;
import com.inttra.mercury.webbl.email.WebBLEmailModule;
import io.dropwizard.core.setup.Environment;

import java.time.Clock;

public class WebBLInjector extends AbstractModule {

    private final WebBLConfig config;
    private final Environment environment;

    public WebBLInjector(WebBLConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    public static WebBLInjector generator(WebBLConfig bc, Environment environment) {
        return new WebBLInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        install(new JestModule(config.getBlElasticSearchConfig()));
        install(new WebBLEmailModule(config));
        bind(AuthClient.class).asEagerSingleton();
        bind(Clock.class).toInstance(Clock.systemUTC());

        if (config.getServiceDefinitions() != null) {
            config.getServiceDefinitions()
                .forEach(sd -> bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(sd.getName()))
                    .toInstance(sd));
        }
    }

    @Provides
    @Named("zip")
    @Singleton
    public SQSListener provideSqsListenerForZipFiles(final SQSClient sqsClient, final WebBLZipInboundProcessorTask processorTask) {
        AppianWayConfig awConfig = config.getAppianWayConfig();
        return new SQSListener(
                sqsClient,
                awConfig.getWaitTimeSeconds(),
                awConfig.getMaxNumberOfMessages(),
                awConfig.getInZIPQueueUrl(),
                processorTask::process
        );
    }

    @Provides
    @Named("pdf")
    @Singleton
    public SQSListener provideSqsListenerForPDFFiles(final SQSClient sqsClient, final WebBLPDFInboundProcessorTask processorTask) {
        AppianWayConfig awConfig = config.getAppianWayConfig();
        return new SQSListener(
                sqsClient,
                awConfig.getWaitTimeSeconds(),
                awConfig.getMaxNumberOfMessages(),
                awConfig.getInPDFQueueUrl(),
                processorTask::process
        );
    }
}
