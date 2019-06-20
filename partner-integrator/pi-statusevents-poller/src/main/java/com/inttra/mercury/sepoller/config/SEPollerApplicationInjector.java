package com.inttra.mercury.sepoller.config;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.name.Names;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.sepoller.listener.Poller;
import com.inttra.mercury.sepoller.scheduler.StatusEventDataFeedExportJob;
import com.inttra.mercury.sepoller.service.SEFeedService;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
public class SEPollerApplicationInjector extends AbstractModule {

    private SEPollerApplicationConfig sePIApplicationConfig;

    private Environment environment;

    SEPollerApplicationInjector(SEPollerApplicationConfig sePIApplicationConfig, Environment environment) {
        this.sePIApplicationConfig = sePIApplicationConfig;
        this.environment = environment;
    }

    public static SEPollerApplicationInjector generator(SEPollerApplicationConfig bc, Environment environment) {
        return new SEPollerApplicationInjector(bc, environment);
    }

    @Provides
    public List<Listener> bridgeListener(SEFeedService seFeedService,
                                         SEPollerApplicationConfig bc,
                                         SQSClient sqsClient) throws Exception {
        List<Listener> lst = bc.getListeners().keySet().stream().map(x -> bc.getListeners().get(x)).map(jobConfig -> {
            try {
                return new Poller(
                        jobConfig,
                        new StatusEventDataFeedExportJob(jobConfig, seFeedService, sqsClient,bc));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toList());
        return lst;
    }

    @Override
    public void configure() {
        final DBIFactory factory = new DBIFactory();
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForSender"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        try {
            DBI jdbi = factory.build(environment, sePIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
