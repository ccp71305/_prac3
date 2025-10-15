package com.inttra.mercury.oceanschedules.collector.config;

import com.amazon.sqs.javamessaging.AmazonSQSExtendedClient;
import com.amazon.sqs.javamessaging.ExtendedClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.client.external.cma.CmaClient;
import com.inttra.mercury.oceanschedules.collector.client.external.hapaglloyd.HapagLyodClient;
import com.inttra.mercury.oceanschedules.collector.client.external.hmm.HmmClient;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.MaerskClient;
import com.inttra.mercury.oceanschedules.collector.client.external.marfret.MarfretClient;
import com.inttra.mercury.oceanschedules.collector.client.external.msc.MscClient;
import com.inttra.mercury.oceanschedules.collector.client.external.neptune.NeptuneClient;
import com.inttra.mercury.oceanschedules.collector.client.external.swire.SwireClient;
import com.inttra.mercury.oceanschedules.collector.client.external.sealead.SealeadClient;
import com.inttra.mercury.oceanschedules.collector.client.external.wisetech.WisetechClient;
import com.inttra.mercury.oceanschedules.collector.client.external.zim.ZimClient;
import com.inttra.mercury.oceanschedules.collector.client.external.evergreen.EvergreenClient;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import io.dropwizard.core.setup.Environment;

public class OceanSchedulesCollectorModule extends AbstractModule {
    private final OceanSchedulesCollectorConfig configuration;
    private final Environment environment;

    public OceanSchedulesCollectorModule(OceanSchedulesCollectorConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesCollectorConfig.class).toInstance(configuration);
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        AmazonS3 s3 = AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build();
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

        if (configuration.getExternalServiceDefinition() != null) {
            bind(ExternalServiceDefinition.class)
                    .annotatedWith(Names.named(configuration.getExternalServiceDefinition().getName()))
                    .toInstance(configuration.getExternalServiceDefinition());

        }

        Multibinder<OceanSchedulesMapper> externalClientBinder = Multibinder.newSetBinder(binder(), OceanSchedulesMapper.class);

        if ("maersk".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(MaerskClient.class);
        } else if ("msc".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(MscClient.class);
        } else if ("cma".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(CmaClient.class);
        } else if ("zim".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())){
            externalClientBinder.addBinding().to(ZimClient.class);
        } else if ("marfret".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(MarfretClient.class);
        }else if ("swire".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(SwireClient.class);
        }else if ("hapaglloyd".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(HapagLyodClient.class);
        } else if ("sealead".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(SealeadClient.class);
        }else if ("neptune".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(NeptuneClient.class);
        }else if ("hmm".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(HmmClient.class);
        }else if ("evergreen".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
            externalClientBinder.addBinding().to(EvergreenClient.class);
        }else if ("wisetech".equalsIgnoreCase(configuration.getExternalServiceDefinition().getName())) {
        externalClientBinder.addBinding().to(WisetechClient.class);
    }
    }
 }
