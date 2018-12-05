package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.filestorage.SimpleFileStorageConfig;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthServiceConfig;
import com.inttra.atlantida.network.cache.CachingConfigs;
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfigs;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = false)
public final class AwUploadsApplicationConfiguration extends ApplicationConfiguration {
    @Valid
    @NotNull
    private SimpleFileStorageConfig fileStorageConfig;

    @Valid
    @NotNull
    private SimpleDynamoDbConfig dynamoDbConfig;

    @Valid
    @NotNull
    private NetworkServiceConfig networkServiceConfig;

    @Valid
    @NotNull
    private AuthServiceConfig authServiceConfig;

    @Valid
    @NotNull
    private CachingConfigs cachingConfigs;

    @Valid
    @NotNull
    private UploadTypeConfigs uploadTypeConfigs;

    @Min(1)
    private int maxUploadSizeInMB;

    private boolean swaggerEnabled;

    @Valid
    private TestingPurposeConfig testingPurposeConfig;
}
