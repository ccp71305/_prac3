package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.inttra.mercury.aw.uploads.infrastructure.aliasing.AliasConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CachingConfig;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CachingConfigsProvider;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.PersistenceConfiguration;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public final class AwUploadsApplicationConfiguration extends ApplicationConfiguration implements CachingConfigsProvider {
    @Valid
    @NotNull
    private FileStorageConfiguration fileStorageConfiguration;

    @Valid
    @NotNull
    private AliasConfiguration aliasConfiguration;

    @Valid
    @NotNull
    private PersistenceConfiguration persistenceConfiguration;

    @Valid
    @NotNull
    private List<CachingConfig> cachingConfigs;

    @Min(1)
    private int maxUploadSizeInMB;

    private boolean swaggerEnabled;

    @Valid
    private TestConfiguration testConfiguration;
}
