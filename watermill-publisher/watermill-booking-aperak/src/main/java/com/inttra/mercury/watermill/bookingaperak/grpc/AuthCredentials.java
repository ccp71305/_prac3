package com.inttra.mercury.watermill.bookingaperak.grpc;

import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.watermill.bookingaperak.config.WatermillServiceConfig;
import io.grpc.CallCredentials;
import io.grpc.Metadata;
import io.grpc.Status;

import jakarta.inject.Inject;
import java.util.concurrent.Executor;

import static io.grpc.Metadata.ASCII_STRING_MARSHALLER;

public class AuthCredentials extends CallCredentials {
    static final Metadata.Key<String> USERNAME_METADATA_KEY = Metadata.Key.of("username", ASCII_STRING_MARSHALLER);
    static final Metadata.Key<String> PASSWORD_METADATA_KEY = Metadata.Key.of("password", ASCII_STRING_MARSHALLER);
    static final Metadata.Key<String> TENANT_METADATA_KEY = Metadata.Key.of("tenant", ASCII_STRING_MARSHALLER);

    private final String userName;
    private final String password;
    private final String tenant;

    @Inject
    public AuthCredentials(WatermillServiceConfig watermillServiceConfig) {
        ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
        this.userName = parameterStoreLookup.lookup(watermillServiceConfig.getUserIdKey());
        this.password = parameterStoreLookup.lookup(watermillServiceConfig.getPasswordKey());
        this.tenant = watermillServiceConfig.getTenant();
    }

    @Override
    public void applyRequestMetadata(
            final RequestInfo requestInfo, final Executor executor, final MetadataApplier metadataApplier) {
        executor.execute(() -> {
            try {
                Metadata headers = new Metadata();
                headers.put(USERNAME_METADATA_KEY, this.userName);
                headers.put(PASSWORD_METADATA_KEY, this.password);
                headers.put(TENANT_METADATA_KEY, this.tenant);
                metadataApplier.apply(headers);
            } catch (Throwable e) {
                metadataApplier.fail(Status.UNAUTHENTICATED.withCause(e));
            }
        });
    }

    @Override
    public void thisUsesUnstableApi() {
        // noop
    }
}
