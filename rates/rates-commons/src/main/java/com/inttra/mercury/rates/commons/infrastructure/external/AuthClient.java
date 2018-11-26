package com.inttra.mercury.rates.commons.infrastructure.external;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.retryer.LoggingRetryListener;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class AuthClient {

    private static final String SERVICE_NAME = "auth";
    static final String GET_TOKEN_PATH = "/auth";
    private static final String RETRYER_MESSAGE = "Cannot auth network client";

    private final Client jerseyClient;
    private final ServiceDefinition authService;
    private Token token;
    private final Retryer<Token> retryer;

    @Inject
    public AuthClient(final Client jerseyClient, final ServiceLocator serviceLocator) {
        this.jerseyClient = jerseyClient;
        this.authService = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.retryer =  RetryerBuilder.<Token>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfRuntimeException()
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(2))
                .withRetryListener(new LoggingRetryListener(RETRYER_MESSAGE))
                .build();
    }

    public synchronized Token getToken() {
        if (token == null || !token.isValid()) {
            try {
                token = retryer.call(this::generateNewToken);
            } catch (ExecutionException | RetryException e) {
                log.error("Failed to get auth token after several attempts", e);
                throw new RuntimeException(e);
            }
        }

        return token;
    }

    public void invalidateToken() {
        token = null;
    }

    private Token generateNewToken() {
        final long start = System.currentTimeMillis();
        final String uri = authService.getUri() + GET_TOKEN_PATH;
        final WebTarget target = jerseyClient.target(uri);
        final Invocation.Builder invocation = target.request()
                .header("grant_type", "client_credentials")
                .header("client_id", authService.getClientId())
                .header("client_secret", authService.getClientSecret());
        final Token token = invocation.get(Token.class);
        log.info("Get call: " + uri + " in (ms): " + (System.currentTimeMillis() - start));
        return token;
    }
}
