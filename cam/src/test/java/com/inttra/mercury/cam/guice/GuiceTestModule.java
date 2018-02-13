package com.inttra.mercury.cam.guice;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.Options;
import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.MutableClock;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.service.external.AuthClient;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

public class GuiceTestModule extends AbstractModule {

    private MutableClock clock = new MutableClock(Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC));
    private WireMockServer networkServicesServer = new WireMockServer(Options.DYNAMIC_PORT);

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private ServiceLocator serviceLocatorMock;
    @Mock
    private AuthClient authClientMock;

    private final User currentUser;
    private final DynamoDBMapper dbMapper;
    private final DynamoDB dynamoDB;
    private final DynamoDbConfig dynamoDbConfig;

    public GuiceTestModule(User currentUser, DynamoDBMapper dbMapper, DynamoDB dynamoDB, DynamoDbConfig dynamoDbConfig) {
        MockitoAnnotations.initMocks(this);
        this.currentUser = currentUser;
        this.dbMapper = dbMapper;
        this.dynamoDB = dynamoDB;
        this.dynamoDbConfig = dynamoDbConfig;
    }

    @Override
    protected void configure() {
        bind(Executor.class).toInstance(Executors.newCachedThreadPool());
        bind(NetworkParticipantServiceClient.class).toInstance(networkParticipantServiceClientMock);
        bind(InttraSecurityContext.class).toInstance(new InttraSecurityContext(() -> currentUser));
        bind(DynamoDBMapper.class).toInstance(dbMapper);
        bind(MutableClock.class).toInstance(clock);
        bind(Clock.class).toInstance(clock);
        bind(DynamoDB.class).toInstance(dynamoDB);
        bind(DynamoDbConfig.class).toInstance(dynamoDbConfig);
        bind(Client.class).toInstance(ClientBuilder.newClient());
        bind(ServiceLocator.class).toInstance(serviceLocatorMock);
        bind(AuthClient.class).toInstance(authClientMock);
        bind(WireMockServer.class).toInstance(networkServicesServer);

        given(authClientMock.getToken()).willReturn(new Token());

        initMockServer();
    }

    private void initMockServer() {
        networkServicesServer.start();

        final String networkServicesHostPort = "http://localhost:" + networkServicesServer.port();
        ImmutableMap<String, String> serviceUrls = ImmutableMap.<String, String>builder()
                .put("geography", networkServicesHostPort)
                .put("carrier-service", networkServicesHostPort)
                .build();

        given(serviceLocatorMock.findService(anyString())).willAnswer((Answer<Optional<ServiceDefinition>>) invocation -> {
            String serviceName = invocation.getArgument(0);
            return Optional.of(new ServiceDefinition(serviceName, serviceUrls.get(serviceName)));
        });
    }
}
