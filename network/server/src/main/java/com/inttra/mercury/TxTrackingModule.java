package com.inttra.mercury;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.config.TxReportConfig;
import com.inttra.mercury.txtracking.report.PreviousDayEndDateTimeTokenResolver;
import com.inttra.mercury.txtracking.report.PreviousDayStartDateTimeTokenResolver;
import com.inttra.mercury.txtracking.report.TokenResolver;
import com.inttra.mercury.txtracking.service.elasticsearch.ContainerEventModuleSearch;
import com.inttra.mercury.txtracking.service.elasticsearch.ModuleSearch;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import java.time.Clock;
import java.util.List;

public class TxTrackingModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;

    public TxTrackingModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(ReprocessConfig.class).toInstance(networkServicesConfig.getReprocessConfig());
        bind(TxReportConfig.class).toInstance(networkServicesConfig.getTxReportConfig());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().build());
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().build());
        environment.jersey().register(MultiPartFeature.class);

        MapBinder<ModuleType, ModuleSearch> moduleSearchBinder = MapBinder.newMapBinder(binder(), ModuleType.class, ModuleSearch.class);
        moduleSearchBinder.addBinding(ModuleType.ContainerEvent).to(ContainerEventModuleSearch.class);
    }

    @Provides
    public List<TokenResolver> tokenResolvers(final PreviousDayStartDateTimeTokenResolver yesterdayStartDateTimeTokenResolver,
                                              final PreviousDayEndDateTimeTokenResolver yesterdayEndDateTimeTokenResolver) {
        return ImmutableList.<TokenResolver>builder()
                .add(yesterdayStartDateTimeTokenResolver)
                .add(yesterdayEndDateTimeTokenResolver)
                .build();
    }
}