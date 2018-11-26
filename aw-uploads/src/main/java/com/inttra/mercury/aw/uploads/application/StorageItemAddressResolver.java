package com.inttra.mercury.aw.uploads.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.aliasing.Alias;
import com.inttra.mercury.aw.uploads.infrastructure.aliasing.AliasConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemAddress;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Singleton
public final class StorageItemAddressResolver {
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final FileStorageConfiguration fileStorageConfiguration;
    private final AliasConfiguration aliasConfiguration;
    private final Clock clock;

    @Inject
    public StorageItemAddressResolver(
            FileStorageConfiguration fileStorageConfiguration,
            AliasConfiguration aliasConfiguration,
            Clock clock) {
        this.fileStorageConfiguration = fileStorageConfiguration;
        this.aliasConfiguration = aliasConfiguration;
        this.clock = clock;
    }

    public FileStorageItemAddress resolve(String application, String type, String fileName, String uniqueId) {
        Optional<Alias> aliasOrEmpty = aliasConfiguration.lookup(application, type);
        Alias alias = aliasOrEmpty.orElseThrow(() -> new RuntimeException(
                "Could not locate the corresponding alias for " + application + "/" + type));

        String currentDate = LocalDateTime.now(clock).format(dateTimeFormatter);
        String path = alias.getArchiveFormatType() + "/" + currentDate + "/internal/"
                + alias.getMftId() + "/" + fileName + "_" + uniqueId;

        return FileStorageItemAddress.builder()
                .bucket(fileStorageConfiguration.getBucket())
                .path(path)
                .build();
    }
}
