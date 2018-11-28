package com.inttra.mercury.aw.uploads.infrastructure.retrying;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryListener;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.network.AuthClient;

import javax.ws.rs.NotAuthorizedException;

@Singleton
public class TokenInvalidatingRetryListener implements RetryListener {
    private final AuthClient authClient;

    @Inject
    public TokenInvalidatingRetryListener(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    public <V> void onRetry(Attempt<V> attempt) {
        if (attempt.hasException() && attempt.getExceptionCause() instanceof NotAuthorizedException) {
            authClient.invalidateToken();
        }
    }
}
