package com.inttra.atlantida.network.auth;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.CompositeRetryListener;
import com.inttra.atlantida.network.retry.LoggingRetryListener;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.ServerErrorException;
import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class RetryerAuthClient implements AuthClient {
    private final AuthClient authClient;
    private final Retryer<AccessToken> retryer;

    @Inject
    public RetryerAuthClient(@Bindings.Raw AuthClient authClient) {
        this.authClient = authClient;
        retryer = RetryerBuilder.<AccessToken>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfExceptionOfType(ProcessingException.class)
                .retryIfExceptionOfType(ServerErrorException.class)
                .retryIfExceptionOfType(NotFoundException.class)
                .retryIfExceptionOfType(WebApplicationException.class)
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new CompositeRetryListener(new LoggingRetryListener("AuthClient error")))
                .build();
    }

    @Override
    public AccessToken requestToken() {
        try {
            return retryer.call(authClient::requestToken);
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof NotAuthorizedException) {
                log.error("Auth: unable to authorize client. Check credentials.", ex);
            } else {
                log.error("Auth: unable to authorize client.", ex);
            }
            throw new UnableObtainAccessTokenException(ex);
        } catch (RetryException ex) {
            log.error("Auth: unable to authorize client after several attempts.", ex);
            throw new UnableObtainAccessTokenException(ex);
        }
    }

    @Override
    public void invalidateToken() {
        authClient.invalidateToken();
    }
}
