package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.inttra.mercury.aw.uploads.infrastructure.aliasing.AliasConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageConfiguration;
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
    private FileStorageConfiguration fileStorageConfiguration;

    @Valid
    @NotNull
    private AliasConfiguration aliasConfiguration;

    @Min(1)
    private int maxUploadSizeInMB;

    private boolean swaggerEnabled;

    @Valid
    private TestConfiguration testConfiguration;
}
