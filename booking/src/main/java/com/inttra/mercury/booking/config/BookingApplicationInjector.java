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
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationServiceCacheImpl;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.common.listener.Listener;
import com.inttra.mercury.booking.common.listener.SQSListener;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.service.DGSServiceCacheImpl;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.inbound.BookingProcessorTask;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.GeographyServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.partnerships.PartnershipService;
import com.inttra.mercury.booking.networkservices.partnerships.PartnershipServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceCacheImpl;
import com.inttra.mercury.booking.outbound.custom.CustomizationConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.filters.JerseyClientRequestLoggingFilter;
import io.dropwizard.client.JerseyClientBuilder;
import io.dropwizard.core.setup.Environment;
import jakarta.inject.Named;
import jakarta.ws.rs.client.Client;
import org.glassfish.jersey.client.ClientProperties;

public class BookingApplicationInjector extends AbstractModule {

    private final BookingConfig bookingConfig;

    private final Environment environment;

    public BookingApplicationInjector(BookingConfig bookingConfig, Environment environment) {
        this.bookingConfig = bookingConfig;
        this.environment = environment;
    }

    public static BookingApplicationInjector generator(BookingConfig bc, Environment environment) {
        return new BookingApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient, final BookingProcessorTask processorTask) {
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

        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
        bind(AmazonS3.class).toInstance(s3);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());

        bind(Listener.class).to(SQSListener.class);

        bind(ElasticsearchConfig.class).toInstance(bookingConfig.getElasticsearchConfig());
        bind(EmailSenderConfig.class).toInstance(bookingConfig.getEmailSenderConfig());

        AppianWayConfig appianWayConfig = bookingConfig.getAppianWayConfig();
        bind(AppianWayConfig.class).toInstance(appianWayConfig);

        CustomizationConfig customizationConfig = bookingConfig.getCustomizationConfig();
        bind(CustomizationConfig.class).toInstance(customizationConfig);

        BookingDetailDao bookingDetailDao = new BookingDetailDao(mapper, dynamoDBMapperConfig);
        bind(S3ArchiveHandler.class).toInstance(new S3ArchiveHandler(bookingDetailDao, bookingConfig.getS3ArchiveBucket(), s3));

        WatermillConfig watermillConfig = bookingConfig.getWatermillConfig();
        bind(WatermillConfig.class).toInstance(watermillConfig);

        bind(GeographyService.class).to(GeographyServiceCacheImpl.class);
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceCacheImpl.class);
        bind(ReferenceDataService.class).to(ReferenceDataServiceCacheImpl.class);
        bind(ParticipantsAliasService.class).to(ParticipantsAliasServiceCacheImpl.class);
        bind(IntegrationProfileFormatService.class).to(IntegrationProfileFormatServiceImpl.class);
        bind(SubscriptionService.class).to(SubscriptionServiceCacheImpl.class);
        bind(UserService.class).to(UserServiceCacheImpl.class);
        bind(OptionalValidationsService.class).to(OptionalValidationServiceCacheImpl.class);
        bind(PartnershipService.class).to(PartnershipServiceImpl.class);
        bind(DGSService.class).to(DGSServiceCacheImpl.class);
        bind(ParticipantAddOnService.class).to(ParticipantAddOnServiceCacheImpl.class);
    }

    @Provides
    @Named("spotRateClient")
    @Singleton
    public Client provideSpotRateClient() {
        Client client = new JerseyClientBuilder(environment).using(bookingConfig.
                getJerseyClientConfiguration()).build("spotRateClient");
        client.register(JerseyClientRequestLoggingFilter.class);
        client.property(ClientProperties.CONNECT_TIMEOUT, bookingConfig.getSpotRatesConfig().getConnectTimeout());
        client.property(ClientProperties.READ_TIMEOUT, bookingConfig.getSpotRatesConfig().getReadTimeout());
        return client;
    }

}
