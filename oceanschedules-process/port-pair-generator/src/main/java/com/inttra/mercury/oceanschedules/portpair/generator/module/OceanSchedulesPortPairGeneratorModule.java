package com.inttra.mercury.oceanschedules.portpair.generator.module;

import com.amazon.sqs.javamessaging.AmazonSQSExtendedClient;
import com.amazon.sqs.javamessaging.ExtendedClientConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.OceanSchedulesPortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.InttraSchedulesMapper;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.MearskScheduleMapper;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.MscScheduleMapper;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.MarfretScheduleMapper;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.*;
import com.inttra.mercury.oceanschedules.portpair.generator.service.ScheduleGeneratorProcessor;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import io.dropwizard.core.setup.Environment;

public class OceanSchedulesPortPairGeneratorModule extends AbstractModule {
    private final OceanSchedulesPortPairGeneratorConfig configuration;
    private final Environment environment;

    public OceanSchedulesPortPairGeneratorModule(OceanSchedulesPortPairGeneratorConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }


    @Override
    protected void configure() {
        install(new JestModule(configuration.getPortPairGeneratorConfig().getEsConfiguration()));
        bind(OceanSchedulesPortPairGeneratorConfig.class).toInstance(configuration);
        bind(PortPairGeneratorConfig.class).toInstance(configuration.getPortPairGeneratorConfig());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        AmazonS3 s3= AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build();
        AmazonDynamoDB dynamoDBClient = AmazonDynamoDBClientBuilder.standard()
                .withRegion(configuration.getPortPairGeneratorConfig().getDynamoConfig().getRegion())
                .build();
        bind(AmazonDynamoDB.class).toInstance(dynamoDBClient);

        bind(AmazonS3.class).toInstance(s3);
        ExtendedClientConfiguration extendedClientConfig =
                new ExtendedClientConfiguration()
                        .withLargePayloadSupportEnabled(s3, configuration.getS3Config().getS3WorkspaceBucket());
        AmazonSQS sqsExtended =
                new AmazonSQSExtendedClient(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_listener).build(), extendedClientConfig);
        bind(AmazonSQS.class).toInstance(sqsExtended);
        if (configuration.getServiceDefinitions() != null) {
            configuration.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        if (configuration.getPortPairGeneratorConfig().getCarrierConfigs() != null) {
            configuration.getPortPairGeneratorConfig().getCarrierConfigs()
                    .forEach(sd -> bind(CarrierConfig.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        Multibinder<InttraSchedulesMapper> externalMapperBinder = Multibinder.newSetBinder(binder(), InttraSchedulesMapper.class);
        externalMapperBinder.addBinding().to(MearskScheduleMapper.class);
        externalMapperBinder.addBinding().to(MscScheduleMapper.class);
        externalMapperBinder.addBinding().to(CmaScheduleMapper.class);
        externalMapperBinder.addBinding().to(ZimScheduleMapper.class);
        externalMapperBinder.addBinding().to(MarfretScheduleMapper.class);
        externalMapperBinder.addBinding().to(SwireScheduleMapper.class);
        externalMapperBinder.addBinding().to(HapagLloydScheduleMapper.class);
        externalMapperBinder.addBinding().to(SealeadScheduleMapper.class);
        externalMapperBinder.addBinding().to(NeptuneScheduleMapper.class);
        externalMapperBinder.addBinding().to(HmmScheduleMapper.class);
        externalMapperBinder.addBinding().to(EvergreenScheduleMapper.class);
        externalMapperBinder.addBinding().to(WisetechScheduleMapper.class);
    }

    @Provides
    @Named("portPairGeneratorHandler")
    static SqsThreadPoolListener getSchedulePortPairHandler(SQSClient sqsClient,
                                                            OceanSchedulesPortPairGeneratorConfig configuration,
                                                            ScheduleGeneratorProcessor processor) {
        return new SqsThreadPoolListener(sqsClient,
                configuration.getPortPairGeneratorConfig().getInboundPortPairSqs(),
                configuration.getPortPairGeneratorConfig().getInboundPortPairThreadPoolConfig(),
                processor::process);
    }


}
