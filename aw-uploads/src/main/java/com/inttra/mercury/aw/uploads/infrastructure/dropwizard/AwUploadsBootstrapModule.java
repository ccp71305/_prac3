package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.clock.DeterministicClockProvider;
import com.inttra.atlantida.filestorage.FileStorageConfig;
import com.inttra.atlantida.filestorage.S3ClientModule;
import com.inttra.atlantida.network.auth.AuthModule;
import com.inttra.atlantida.network.networkparticipant.NetworkParticipantModule;
import com.inttra.atlantida.network.txtracking.TxTrackingModule;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.mercury.aw.uploads.infrastructure.id.CompactIntegerIdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.id.IdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.id.RandomIdFactory;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.RepositoryModule;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.ReactorModule;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfigs;
import io.dropwizard.setup.Environment;

import java.time.Clock;

import static com.google.common.base.Preconditions.checkNotNull;

public final class AwUploadsBootstrapModule extends AbstractModule {
    private final AwUploadsApplicationConfiguration configuration;
    private final Environment environment;

    public AwUploadsBootstrapModule(AwUploadsApplicationConfiguration configuration, Environment environment) {
        this.configuration = checkNotNull(configuration, "configuration");
        this.environment = checkNotNull(environment, "environment");
    }

    @Override
    protected void configure() {
        bind(AwUploadsApplicationConfiguration.class).toInstance(configuration);
        bind(FileStorageConfig.class).toInstance(configuration.getFileStorageConfig());
        bind(UploadTypeConfigs.class).toInstance(configuration.getUploadTypeConfigs());

        environment.getApplicationContext().setMaxFormContentSize(configuration.getMaxUploadSizeInMB());

        bind(Clock.class).toProvider(clockProvider());
        bind(IdFactory.class).toInstance(idFactory());

        installModules();
    }

    private void installModules() {
        final TestingPurposeConfig testingPurposeConfig = configuration.getTestingPurposeConfig();

        install(new ReactorModule());
        install(new NetworkParticipantModule(
                configuration.getNetworkServiceConfig(),
                configuration.getCachingConfigs().getNetworkParticipantByCompanyIdConfig(),
                configuration.getCachingConfigs().getNetworkParticipantByScacConfig()));
        install(new AuthModule(
                configuration.getAuthServiceConfig()));
        install(new TxTrackingModule(
                configuration.getNetworkServiceConfig()));
        install(new S3ClientModule(
                testingPurposeConfig != null ? testingPurposeConfig.getS3AWSEndpoint() : null));
        install(new DynamoClientModule(
                configuration.getDynamoDbConfig(),
                testingPurposeConfig != null ? testingPurposeConfig.getDynamoAWSEndpoint() : null));
        install(new RepositoryModule());
    }

    private Provider<Clock> clockProvider() {
        TestingPurposeConfig testingPurposeConfig = configuration.getTestingPurposeConfig();
        return testingPurposeConfig != null ? deterministicClockProvider(testingPurposeConfig) : Clock::systemUTC;
    }

    private Provider<Clock> deterministicClockProvider(TestingPurposeConfig testingPurposeConfig) {
        DeterministicClockProvider deterministicClockProvider =
                new DeterministicClockProvider(testingPurposeConfig.getClockFilePath());
        return deterministicClockProvider::get;
    }

    private IdFactory idFactory() {
        final TestingPurposeConfig testingPurposeConfig = configuration.getTestingPurposeConfig();
        return testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()
                ? new CompactIntegerIdFactory()
                : new RandomIdFactory();
    }
}
