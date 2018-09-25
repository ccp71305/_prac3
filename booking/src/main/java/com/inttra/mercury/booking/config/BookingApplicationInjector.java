package com.inttra.mercury.booking.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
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
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.EventPublisher;
import com.inttra.mercury.booking.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.common.listener.Listener;
import com.inttra.mercury.booking.common.listener.SQSListener;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.GeographyServiceCacheImpl;
import com.inttra.mercury.booking.outbound.services.DummyOutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.module.JestModule;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;

import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;

public class BookingApplicationInjector extends AbstractModule {

    private BookingConfig bookingConfig;
    
    private Environment environment;

    public BookingApplicationInjector(BookingConfig bookingConfig, Environment environment) {
        this.bookingConfig = bookingConfig;
        this.environment = environment;
    }

    public static BookingApplicationInjector generator(BookingConfig bc, Environment environment) {
        return new BookingApplicationInjector(bc, environment);
    }
    
    @Provides
    @Singleton
    public SQSListener sqsListener( final SQSClient sqsClient, final BookingProcessorTask processorTask) {
        AppianWayConfig awConfig = bookingConfig.getAppianWayConfig();
        return new SQSListener(
            sqsClient,
            awConfig.getWaitTimeSeconds(),
            awConfig.getMaxNumberOfMessages(),
            awConfig.getInQueueUrl(),
            processorTask::process
        );
    }

    @Override
    public void configure() {

        install(MetricsInstrumentationModule.builder().withMetricRegistry(environment.metrics()).build());

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(bookingConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (bookingConfig.getServiceDefinitions() != null) {
            bookingConfig.getServiceDefinitions()
                .forEach(sd -> bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(sd.getName()))
                    .toInstance(sd));
        }

        install(new JestModule(bookingConfig.getElasticsearchConfig()));


        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
        bind(AmazonS3.class).toInstance(s3);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());

        bind(Listener.class).to(SQSListener.class);

        bind(ElasticsearchConfig.class).toInstance(bookingConfig.getElasticsearchConfig());
        bind(EmailSenderConfig.class).toInstance(bookingConfig.getEmailSenderConfig());

        SynchronousQueue processorWorkQueue = new SynchronousQueue<>();
        ExecutorService processorExecutor = environment.lifecycle().executorService("processor")
                .minThreads(3)
                .maxThreads(3)
                .keepAliveTime(Duration.seconds(0))
                .workQueue(processorWorkQueue)
                .shutdownTime(Duration.seconds(60))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(ExecutorService.class).annotatedWith(Names.named("processor")).toInstance(processorExecutor);
        
        AppianWayConfig appianWayConfig = bookingConfig.getAppianWayConfig();
        bind(AppianWayConfig.class).toInstance(appianWayConfig);

        int numberOfThread = Runtime.getRuntime().availableProcessors() * 4; // depends on the ratio of thread wait and thread compute
        // Assume : (Queue capacity depends on what the peak is)
        // (a) number of peak users is 2 times of the number of thread
        // (b) the peak last 60s
        // (c) each user submit interval is 2s
        // (d) each task takes 2s to process
        // Queue Capacity = a * thread * b / c - thread * b / d
        int queueCapacity = numberOfThread * (60 / 2) * (2 -1);
        ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(queueCapacity);
        // The time to clean up the queue
        Duration shutdownTime = Duration.seconds(2 * queueCapacity / numberOfThread);
        ExecutorService outboundExecutor;
        if (appianWayConfig.isOutboundEnabled()) {
            outboundExecutor = environment.lifecycle().executorService("outbound")
                    .minThreads(numberOfThread)
                    .maxThreads(numberOfThread)
                    .keepAliveTime(Duration.seconds(0))
                    .workQueue(outboundWorkQueue)
                    .shutdownTime(shutdownTime)
                    .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                    .build();
            bind(ExecutorService.class).annotatedWith(Names.named("outbound")).toInstance(outboundExecutor);
            bind(OutboundService.class).to(OutboundServiceImpl.class);
        	bind(EventPublisher.class).to(SNSEventPublisher.class);
        	
        } else {
            //Reluctantly adding this as integration tests instantiate OutboundServiceImpl even though PR config 
            //disables Outbound.
            outboundExecutor = environment.lifecycle().executorService("outbound").maxThreads(1).build();
            bind(ExecutorService.class).annotatedWith(Names.named("outbound")).toInstance(outboundExecutor);
            bind(OutboundService.class).to(DummyOutboundService.class);
            bind(EventPublisher.class).to(DummyEventPublisher.class);
        }

        BookingDetailDao bookingDetailDao = new BookingDetailDao(mapper, dynamoDBMapperConfig);
        bind(S3ArchiveHandler.class).toInstance(new S3ArchiveHandler(bookingDetailDao, bookingConfig.getS3ArchiveBucket(), s3));

        bind(GeographyService.class).to(GeographyServiceCacheImpl.class);

        environment.lifecycle().addLifeCycleListener(new BookingAppLifecycleListener(environment,
            outboundExecutor, outboundWorkQueue, processorExecutor, processorWorkQueue));
    }
    
    


}
