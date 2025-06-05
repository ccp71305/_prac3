package com.inttra.mercury.oceanschedules.process.aggregator.module;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.task.SchedulesAggregatorTask;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.QueueExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventPublisher;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.SNSEventPublisher;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SNSClient;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;

import java.time.Clock;

public class SchedulesAggregatorModule extends AbstractModule {

    private final OceanSchedulesAggregatorConfig configuration;

    public SchedulesAggregatorModule(OceanSchedulesAggregatorConfig config) {
        this.configuration = config;
    }

    @Override
    protected void configure() {
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_listener).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());

        bind(OceanSchedulesAggregatorConfig.class).toInstance(configuration);
        Client client = ClientBuilder.newClient();
        bind(Client.class).toInstance(client);
        bind(EventHandlerConfig.class).toInstance(configuration.getEventHandlerConfig());
        bind(ExceptionEventHandler.class).to(QueueExceptionEventHandler.class);
        bind(MessageSender.class).to(SQSClient.class);
        bind(Listener.class).to(SQSListener.class);
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(RestHighLevelClient.class).toInstance(newClient(this.configuration.getEsConfiguration()));

        this.configuration.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });
    }

    private RestHighLevelClient newClient(ElasticSearchServiceConfig config) {
        AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
        AWS4Signer signer = new AWS4Signer();
        signer.setServiceName(config.getService());
        signer.setRegionName(config.getRegion());

        AwsRequestSigner interceptor = new AwsRequestSigner(config.getService(), signer, credentialsProvider);

        return new RestHighLevelClient(RestClient.builder(HttpHost.create(config.getEndpointUrl()))
                .setHttpClientConfigCallback(hacb -> hacb.addInterceptorLast(interceptor)));
    }


    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient,
                                   final SchedulesAggregatorTask aggregatorTask) {
        return new SQSListener(
                sqsClient,
                configuration.getAwsConfig().getWaitTimeSeconds(),
                configuration.getAwsConfig().getMaxNumberOfMessages(),
                configuration.getAwsConfig().getInQueueUrl(),
                aggregatorTask::process,
                configuration.getAwsConfig().getExitOnEmptyQueue());
    }

    @Provides
    @Singleton
    EventPublisher snsEventPublisher(final AmazonSNS amazonSNS) {
        return new SNSEventPublisher(configuration.getAwsConfig().getSnsTopicArn(), new SNSClient(amazonSNS));
    }

}
