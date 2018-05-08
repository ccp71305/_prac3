package com.inttra.mercury.cfast.dashboards;

import com.amazonaws.services.dynamodbv2.local.shared.access.AmazonDynamoDBLocal;
import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.metrics.impl.NullMetricsFactory;
import com.amazonaws.services.kinesis.metrics.interfaces.IMetricsFactory;
import com.codahale.metrics.health.HealthCheckRegistry;
import com.google.inject.AbstractModule;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.DynamoDbModule;
import com.inttra.mercury.cfast.dashboards.config.StreamWorkersModule;
import com.inttra.mercury.cfast.dashboards.core.MutableClock;
import com.inttra.mercury.cfast.networkclients.AuthClient;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipantServiceClient;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class TestModule extends AbstractModule {

    protected static final String TABLE_NAME_PREFIX = "";

    private Environment environmentMock = mock(Environment.class);
    private MutableClock clock = new MutableClock(Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC));

    private AmazonDynamoDBLocal amazonDynamoDBLocal;
    private CfastDashboardsConfig cfastDashboardsConfig;

    public TestModule(AmazonDynamoDBLocal amazonDynamoDBLocal,
                      CfastDashboardsConfig cfastDashboardsConfig) {
        this.amazonDynamoDBLocal = amazonDynamoDBLocal;
        this.cfastDashboardsConfig = cfastDashboardsConfig;

        given(environmentMock.lifecycle()).willReturn(mock(LifecycleEnvironment.class));
        given(environmentMock.healthChecks()).willReturn(mock(HealthCheckRegistry.class));
    }

    @Override
    protected void configure() {
        bind(NetworkParticipantServiceClient.class).toInstance(mock(NetworkParticipantServiceClient.class));
        bind(CountryToContinentMapper.class).toInstance(mock(CountryToContinentMapper.class));
        bind(AuthClient.class).toInstance(mock(AuthClient.class));

        bind(AmazonDynamoDBStreamsAdapterClient.class)
                .toInstance(new AmazonDynamoDBStreamsAdapterClient(amazonDynamoDBLocal.amazonDynamoDBStreams()));

        bind(IMetricsFactory.class).toInstance(new NullMetricsFactory());

        bind(Environment.class).toInstance(environmentMock);

        bind(CfastDashboardsConfig.class).toInstance(cfastDashboardsConfig);

        bind(Clock.class).toInstance(clock);

        install(new DynamoDbModule(amazonDynamoDBLocal.amazonDynamoDB(), cfastDashboardsConfig, environmentMock));
        install(new StreamWorkersModule(environmentMock));
        install(new CustomerDashboardStoreModule());
        install(new CarrierDashboardStoreModule());
    }
}
