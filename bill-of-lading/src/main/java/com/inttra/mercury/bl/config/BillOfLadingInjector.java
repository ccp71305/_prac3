package com.inttra.mercury.bl.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.bl.networkservices.providers.ProvidersService;
import com.inttra.mercury.bl.networkservices.providers.ProvidersServiceImpl;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.core.setup.Environment;

public class BillOfLadingInjector extends AbstractModule {

    private final BillOfLadingConfig config;

    private final Environment environment;

    public BillOfLadingInjector(BillOfLadingConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    public static BillOfLadingInjector generator(BillOfLadingConfig bc, Environment environment) {
        return new BillOfLadingInjector(bc, environment);
    }

    @Override
    public void configure() {

        if (config.getServiceDefinitions() != null) {
            config.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        bind(String.class).annotatedWith(Names.named("eblJsonS3ArchiveBucket")).toInstance(config.getEblJsonS3ArchiveBucket());
        bind(String.class).annotatedWith(Names.named("eblEtlS3ArchiveBucket")).toInstance(config.getEblEtlS3ArchiveBucket());

        AmazonS3 s3 = AmazonS3ClientBuilder.standard()
                .withClientConfiguration(new ClientConfiguration()
                .withMaxErrorRetry(5))
                .build();
        bind(AmazonS3.class).toInstance(s3);

        bind(ElasticsearchConfig.class).toInstance(config.getElasticsearchConfig());

        bind(ProvidersService.class).to(ProvidersServiceImpl.class);
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceImpl.class);
    }
}
