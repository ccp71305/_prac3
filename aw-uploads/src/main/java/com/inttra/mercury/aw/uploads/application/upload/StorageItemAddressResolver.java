package com.inttra.mercury.aw.uploads.application.upload;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileAddress;
import com.inttra.atlantida.filestorage.FileStorageConfig;
import com.inttra.atlantida.filestorage.ImmutableFileAddress;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfig;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfigs;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Singleton
public final class StorageItemAddressResolver {
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final FileStorageConfig fileStorageConfig;
    private final UploadTypeConfigs uploadTypeConfigs;
    private final Provider<Clock> clock;

    @Inject
    public StorageItemAddressResolver(
            FileStorageConfig fileStorageConfig,
            UploadTypeConfigs uploadTypeConfigs,
            Provider<Clock> clock) {
        this.fileStorageConfig = fileStorageConfig;
        this.uploadTypeConfigs = uploadTypeConfigs;
        this.clock = clock;
    }

    public FileAddress resolve(String application, String type, String uniqueId) {
        Optional<UploadTypeConfig> uploadTypeConfigOrEmpty = uploadTypeConfigs.lookup(application, type);
        UploadTypeConfig uploadTypeConfig = uploadTypeConfigOrEmpty.orElseThrow(() -> new RuntimeException(
                "Could not locate the corresponding uploadTypeConfig for " + application + "/" + type));

        if (uploadTypeConfig.getArchiveFormatType() == null || uploadTypeConfig.getMftId() == null) {
            throw new RuntimeException("Could not locate the archiveFormatType and/or mftId");
        }

        String currentDate = LocalDateTime.now(clock.get()).format(dateTimeFormatter);
        String path = uploadTypeConfig.getArchiveFormatType() + "/" + currentDate + "/internal/"
                + uploadTypeConfig.getMftId() + "/" + uniqueId;

        return ImmutableFileAddress.builder()
                .bucket(fileStorageConfig.getBucket())
                .path(path)
                .build();
    }
}
