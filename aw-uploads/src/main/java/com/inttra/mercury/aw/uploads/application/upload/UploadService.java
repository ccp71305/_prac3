package com.inttra.mercury.aw.uploads.application.upload;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileAddress;
import com.inttra.atlantida.filestorage.FileMetaData;
import com.inttra.atlantida.filestorage.FileStorageWriter;
import com.inttra.mercury.aw.uploads.application.status.UpdateStatusCommand;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.domain.UploadStatusFactory;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import com.inttra.mercury.aw.uploads.infrastructure.utils.StringUtils;

@Singleton
public final class UploadService {
    private final FileStorageWriter fileStorageWriter;
    private final StorageItemAddressResolver storageItemAddressResolver;
    private final StorageItemMetaDataBuilder storageItemMetaDataBuilder;
    private final UploadStatusRepository uploadStatusRepository;
    private final UploadStatusFactory uploadStatusFactory;
    private final Reactor<UpdateStatusCommand> reactor;

    @Inject
    public UploadService(
            FileStorageWriter fileStorageWriter,
            StorageItemAddressResolver storageItemAddressResolver,
            StorageItemMetaDataBuilder storageItemMetaDataBuilder,
            UploadStatusRepository uploadStatusRepository,
            UploadStatusFactory uploadStatusFactory,
            Reactor<UpdateStatusCommand> reactor) {
        this.fileStorageWriter = fileStorageWriter;
        this.storageItemAddressResolver = storageItemAddressResolver;
        this.storageItemMetaDataBuilder = storageItemMetaDataBuilder;
        this.uploadStatusRepository = uploadStatusRepository;
        this.uploadStatusFactory = uploadStatusFactory;
        this.reactor = reactor;
    }

    public UploadResponse uploadJson(UploadJsonCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(), command.getApplication(),
                command.getType(), command.getTenantContext());
        FileAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadStatus.getUploadTrackingId());
        FileMetaData metaData = storageItemMetaDataBuilder.create(
                command.getFileName(), uploadStatus.getUploadTrackingId(), command.getTenantContext());

        uploadStatusRepository.save(uploadStatus);
        fileStorageWriter.put(address, metaData, StringUtils.toInputStream(command.getContent()));
        reactor.put(UpdateStatusCommand.builder()
                .uploadTrackingId(uploadStatus.getUploadTrackingId())
                .build());

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }

    public UploadResponse uploadFile(UploadFileCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(), command.getApplication(),
                command.getType(), command.getTenantContext());
        FileAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadStatus.getUploadTrackingId());
        FileMetaData metaData = storageItemMetaDataBuilder.create(
                command.getFileName(), uploadStatus.getUploadTrackingId(), command.getTenantContext());

        uploadStatusRepository.save(uploadStatus);
        fileStorageWriter.put(address, metaData, command.getContent());
        reactor.put(UpdateStatusCommand.builder()
                .uploadTrackingId(uploadStatus.getUploadTrackingId())
                .build());

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }
}
