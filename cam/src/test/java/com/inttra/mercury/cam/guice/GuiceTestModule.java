package com.inttra.mercury.cam.guice;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.MutableClock;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class GuiceTestModule extends AbstractModule {

    private MutableClock clock = new MutableClock(Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC));

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private GeographyClient geographyClientMock;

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
        bind(CarrierServiceServiceClient.class).toInstance(carrierServiceClientMock);
        bind(GeographyClient.class).toInstance(geographyClientMock);
        bind(InttraSecurityContext.class).toInstance(new InttraSecurityContext(() -> currentUser));
        bind(DynamoDBMapper.class).toInstance(dbMapper);
        bind(MutableClock.class).toInstance(clock);
        bind(Clock.class).toInstance(clock);
        bind(DynamoDB.class).toInstance(dynamoDB);
        bind(DynamoDbConfig.class).toInstance(dynamoDbConfig);
    }
}
