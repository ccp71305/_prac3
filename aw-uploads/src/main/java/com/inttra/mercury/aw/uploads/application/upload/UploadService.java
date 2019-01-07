package com.inttra.mercury.aw.uploads.application.upload;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileAddress;
import com.inttra.atlantida.filestorage.FileMetaData;
import com.inttra.atlantida.filestorage.FileStorageWriter;
import com.inttra.mercury.aw.uploads.application.status.StatusCheckScheduler;
import com.inttra.mercury.aw.uploads.application.status.UpdateStatusCommand;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.domain.UploadStatusFactory;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import com.inttra.mercury.aw.uploads.infrastructure.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
@Slf4j
public final class UploadService {
    private final FileStorageWriter fileStorageWriter;
    private final StorageItemAddressResolver storageItemAddressResolver;
    private final StorageItemMetaDataBuilder storageItemMetaDataBuilder;
    private final UploadStatusRepository uploadStatusRepository;
    private final UploadStatusFactory uploadStatusFactory;
    private final StatusCheckScheduler statusCheckScheduler;
    private final Clock clock;

    @Inject
    public UploadService(
            FileStorageWriter fileStorageWriter,
            StorageItemAddressResolver storageItemAddressResolver,
            StorageItemMetaDataBuilder storageItemMetaDataBuilder,
            UploadStatusRepository uploadStatusRepository,
            UploadStatusFactory uploadStatusFactory,
            StatusCheckScheduler statusCheckScheduler, Clock clock) {
        this.fileStorageWriter = fileStorageWriter;
        this.storageItemAddressResolver = storageItemAddressResolver;
        this.storageItemMetaDataBuilder = storageItemMetaDataBuilder;
        this.uploadStatusRepository = uploadStatusRepository;
        this.uploadStatusFactory = uploadStatusFactory;
        this.statusCheckScheduler = statusCheckScheduler;
        this.clock = clock;
    }

    public UploadResponse uploadJson(UploadJsonCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(), command.getApplication(),
                command.getType(), command.getTenantContext());
        FileAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), uploadStatus.getUploadTrackingId());
        FileMetaData metaData = storageItemMetaDataBuilder.create(
                command.getFileName(), uploadStatus.getUploadTrackingId(), command.getTenantContext());

        fileStorageWriter.put(address, metaData, StringUtils.toInputStream(command.getContent()));
        trySaveUploadStatus(uploadStatus);
        scheduleStatusChecks(command.getTenantContext(), uploadStatus.getUploadTrackingId());

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }

    public UploadResponse uploadFile(UploadFileCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(), command.getApplication(),
                command.getType(), command.getTenantContext());
        FileAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), uploadStatus.getUploadTrackingId());
        FileMetaData metaData = storageItemMetaDataBuilder.create(
                command.getFileName(), uploadStatus.getUploadTrackingId(), command.getTenantContext());

        fileStorageWriter.put(address, metaData, command.getContent());
        trySaveUploadStatus(uploadStatus);
        scheduleStatusChecks(command.getTenantContext(), uploadStatus.getUploadTrackingId());

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }

    private void trySaveUploadStatus(UploadStatus uploadStatus) {
        try {
            uploadStatusRepository.save(uploadStatus);
        } catch (Exception ex) {
            log.warn("Unable to save upload status with id " + uploadStatus.getUploadTrackingId()
                    + " to the repository.", ex);
        }
    }

    private void scheduleStatusChecks(TenantContext tenantContext, String uploadTrackingId) {
        UpdateStatusCommand statusCommand = UpdateStatusCommand.builder()
                .tenantContext(tenantContext)
                .uploadTrackingId(uploadTrackingId)
                .build();
        LocalDateTime now = LocalDateTime.now(clock);
        statusCheckScheduler.schedule(statusCommand,
                now.plusSeconds(5),
                now.plusSeconds(10),
                now.plusSeconds(20),
                now.plusSeconds(40),
                now.plusSeconds(80),
                now.plusSeconds(160),
                now.plusSeconds(320),
                now.plusSeconds(640),
                now.plusSeconds(1280),
                now.plusSeconds(2560));
    }
}
