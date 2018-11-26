package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.google.inject.AbstractModule;
import com.inttra.mercury.aw.uploads.infrastructure.aliasing.AliasConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.id.CompactIntegerIdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.id.IdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.id.RandomIdFactory;
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static com.google.common.base.Preconditions.checkNotNull;

public final class AwUploadsBootstrapModule extends AbstractModule {
    private final AwUploadsApplicationConfiguration awUploadsApplicationConfiguration;
    private final Environment environment;

    public AwUploadsBootstrapModule(AwUploadsApplicationConfiguration awUploadsApplicationConfiguration, Environment environment) {
        this.awUploadsApplicationConfiguration = checkNotNull(awUploadsApplicationConfiguration, "awUploadsApplicationConfiguration");
        this.environment = checkNotNull(environment, "environment");
    }

    @Override
    protected void configure() {
        bind(AwUploadsApplicationConfiguration.class).toInstance(awUploadsApplicationConfiguration);
        bind(FileStorageConfiguration.class).toInstance(awUploadsApplicationConfiguration.getFileStorageConfiguration());
        bind(AliasConfiguration.class).toInstance(awUploadsApplicationConfiguration.getAliasConfiguration());

        bind(Environment.class).toInstance(environment);
        bind(Clock.class).toInstance(clock());
        bind(IdFactory.class).toInstance(idFactory());

        environment.getApplicationContext()
                .setMaxFormContentSize(awUploadsApplicationConfiguration.getMaxUploadSizeInMB());
    }

    private Clock clock() {
        return awUploadsApplicationConfiguration.getTestConfiguration() == null
                ? Clock.systemUTC()
                : Clock.fixed(Instant.from(Instant.parse("2018-11-19T10:15:30.00Z")), ZoneOffset.UTC);
    }

    private IdFactory idFactory() {
        return awUploadsApplicationConfiguration.getTestConfiguration() == null
                ? new RandomIdFactory()
                : new CompactIntegerIdFactory();
    }
}
