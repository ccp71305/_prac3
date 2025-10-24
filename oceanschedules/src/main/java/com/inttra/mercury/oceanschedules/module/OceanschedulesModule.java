package com.inttra.mercury.oceanschedules.module;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.cma.CmaPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.evergreen.EvergreenPortPairBuilder;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.HapagLloydPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.hmm.HmmPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.maersk.MaerskPortPairBuilder;
import com.inttra.mercury.oceanschedules.client.external.msc.MscPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.neptune.NeptunePortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.swire.SwirePortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.wisetech.WisetechPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.zim.ZimPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.marfret.MarfretPortpairBuilder;
import com.inttra.mercury.oceanschedules.client.external.sealead.SeaLeadPortpairBuilder;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.dynamodb.DynamoSupport;
import io.dropwizard.core.setup.Environment;

public class OceanschedulesModule  extends AbstractModule {
    private final OceanSchedulesConfig configuration;
    private final Environment environment;

    public OceanschedulesModule(OceanSchedulesConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesConfig.class).toInstance(configuration);
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());
        install(new JestModule(configuration.getElasticSearchConfig()));

        this.configuration.getMercuryServiceDefinitions().
                forEach(serviceDefinition ->{
                    bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(serviceDefinition.getName()))
                            .toInstance(serviceDefinition);
                });

        Multibinder<ExternalClient> externalClientBinder = Multibinder.newSetBinder(binder(), ExternalClient.class);
        this.configuration.getExternalServiceDefinitions().
                forEach(externalServiceDefinition ->{
                    bind(ExternalServiceDefinition.class)
                            .annotatedWith(Names.named(externalServiceDefinition.getName()))
                            .toInstance(externalServiceDefinition);
                    // Configurations may be different per environment. Only add what has been defined in config file.
                    // NOTE: MaerskClient not added to list as it will not be used for runtime API calls.
                  /*  if (SharedConstants.CMA_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(CmaClient.class);
                    } else if (SharedConstants.SPIL_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(SpilClient.class);
                    } else if (SharedConstants.HS_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(HamburgSudClient.class);
                    } else if (SharedConstants.WECC_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(WeccClient.class);
                    } else if (SharedConstants.MSC_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(MscClient.class);
                    } else if (SharedConstants.ONE_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(OneClient.class);
                    } else if (SharedConstants.MARFRET_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(MarfretClient.class);
                    } else if (SharedConstants.SWIRE_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(SwireClient.class);
                    } else if (SharedConstants.ZIM_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(ZimClient.class);
                    } else if (SharedConstants.SEALEAD_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(SeaLeadClient.class);
                    }else if (SharedConstants.HAPAGLLOYD_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(HapagLloydClient.class);
                    }else if (SharedConstants.HMM_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(HmmClient.class);
                    }else if (SharedConstants.EVERGREEN_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(EvergreenClient.class);
                    }else if (SharedConstants.NEPTUNE_DEF_KEY.equalsIgnoreCase(externalServiceDefinition.getName())) {
                        externalClientBinder.addBinding().to(NeptuneClient.class);
                    }*/
                });

        Multibinder<PortPairRequestBuilder> requestBuilderBinder = Multibinder.newSetBinder(binder(), PortPairRequestBuilder.class);
        requestBuilderBinder.addBinding().to(MaerskPortPairBuilder.class);
        requestBuilderBinder.addBinding().to(MscPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(CmaPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(ZimPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(MarfretPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(SwirePortpairBuilder.class);
        requestBuilderBinder.addBinding().to(HapagLloydPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(SeaLeadPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(NeptunePortpairBuilder.class);
        requestBuilderBinder.addBinding().to(HmmPortpairBuilder.class);
        requestBuilderBinder.addBinding().to(EvergreenPortPairBuilder.class);
        requestBuilderBinder.addBinding().to(WisetechPortpairBuilder.class);
        AmazonDynamoDB client = DynamoSupport.newClient(configuration.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(configuration.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, configuration.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);
    }
}
