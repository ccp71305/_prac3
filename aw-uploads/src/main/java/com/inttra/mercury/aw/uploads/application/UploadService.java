package com.inttra.mercury.aw.uploads.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.domain.UploadStatusFactory;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorage;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemAddress;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemMetaData;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;

@Singleton
public final class UploadService {
    private final FileStorage fileStorage;
    private final StorageItemAddressResolver storageItemAddressResolver;
    private final StorageItemMetaDataBuilder storageItemMetaDataBuilder;
    private final UploadStatusRepository uploadStatusRepository;
    private final UploadStatusFactory uploadStatusFactory;

    @Inject
    public UploadService(
            FileStorage fileStorage,
            StorageItemAddressResolver storageItemAddressResolver,
            StorageItemMetaDataBuilder storageItemMetaDataBuilder,
            UploadStatusRepository uploadStatusRepository,
            UploadStatusFactory uploadStatusFactory) {
        this.fileStorage = fileStorage;
        this.storageItemAddressResolver = storageItemAddressResolver;
        this.storageItemMetaDataBuilder = storageItemMetaDataBuilder;
        this.uploadStatusRepository = uploadStatusRepository;
        this.uploadStatusFactory = uploadStatusFactory;
    }

    public UploadResponse uploadJson(UploadJsonCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(),
                command.getApplication(),
                command.getType(),
                command.getTenantContext());

        FileStorageItemAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadStatus.getUploadTrackingId());
        FileStorageItemMetaData metaData = storageItemMetaDataBuilder.create(
                command.getTenantContext().getCompanyId(), command.getFileName(), uploadStatus.getUploadTrackingId());

        fileStorage.put(address, metaData, command.getContent());
        uploadStatusRepository.save(uploadStatus);

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }

    public UploadResponse uploadFile(UploadFileCommand command) {
        UploadStatus uploadStatus = uploadStatusFactory.createForNewUpload(
                command.getFileName(),
                command.getApplication(),
                command.getType(),
                command.getTenantContext());

        FileStorageItemAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadStatus.getUploadTrackingId());
        FileStorageItemMetaData metaData = storageItemMetaDataBuilder.create(
                command.getTenantContext().getCompanyId(), command.getFileName(), uploadStatus.getUploadTrackingId());

        fileStorage.put(address, metaData, command.getContent());
        uploadStatusRepository.save(uploadStatus);

        return new UploadResponse(uploadStatus.getUploadTrackingId());
    }
}
