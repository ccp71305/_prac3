package com.inttra.mercury.webbl.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.webbl.common.listener.SQSListener;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.zip.WebBLZipInboundProcessorTask;
import com.inttra.mercury.webbl.networkservices.auth.AuthClient;
import io.dropwizard.core.setup.Environment;

import java.time.Clock;
import java.util.Arrays;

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
        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
        bind(AmazonS3.class).toInstance(s3);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());
        bindJestClient(config.getBlElasticSearchConfig());
        bind(AuthClient.class).asEagerSingleton();
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(EmailSenderConfig.class).toInstance(config.getEmailSenderConfig());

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

    @Provides
    @Singleton
    protected EventPublisher createEventPublisher(WebBLConfig config, final SNSClient snsClient) {
        return new SNSEventPublisher(config.getSnsEventTopicArn(), snsClient);
    }

    @Provides
    @Singleton
    protected EmailTemplatesLoader createEmailTemplateLoader() {
        return new EmailTemplatesLoader(Arrays.asList("SuccessTemplate.json", "ErrorTemplate.json"));
    }


    private void bindJestClient(ESConfiguration esConfiguration) {
        install(new JestModule(esConfiguration));
    }
}
