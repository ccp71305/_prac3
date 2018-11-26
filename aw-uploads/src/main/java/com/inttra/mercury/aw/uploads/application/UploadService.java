package com.inttra.mercury.aw.uploads.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorage;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemAddress;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageItemMetaData;
import com.inttra.mercury.aw.uploads.infrastructure.id.IdFactory;

@Singleton
public final class UploadService {
    private final FileStorage fileStorage;
    private final StorageItemAddressResolver storageItemAddressResolver;
    private final StorageItemMetaDataBuilder storageItemMetaDataBuilder;
    private final IdFactory idFactory;

    @Inject
    public UploadService(
            FileStorage fileStorage,
            StorageItemAddressResolver storageItemAddressResolver,
            StorageItemMetaDataBuilder storageItemMetaDataBuilder,
            IdFactory idFactory) {
        this.fileStorage = fileStorage;
        this.storageItemAddressResolver = storageItemAddressResolver;
        this.storageItemMetaDataBuilder = storageItemMetaDataBuilder;
        this.idFactory = idFactory;
    }

    public UploadResponse uploadJson(UploadJsonCommand command) {
        String uploadTrackingId = idFactory.get();
        FileStorageItemAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadTrackingId);
        FileStorageItemMetaData metaData = storageItemMetaDataBuilder.create(
                command.getCompanyId(), command.getFileName(), uploadTrackingId);
        fileStorage.put(address, metaData, command.getContent());
        return new UploadResponse(uploadTrackingId);
    }

    public UploadResponse uploadFile(UploadFileCommand command) {
        String uploadTrackingId = idFactory.get();
        FileStorageItemAddress address = storageItemAddressResolver.resolve(
                command.getApplication(), command.getType(), command.getFileName(), uploadTrackingId);
        FileStorageItemMetaData metaData = storageItemMetaDataBuilder.create(
                command.getCompanyId(), command.getFileName(), uploadTrackingId);
        fileStorage.put(address, metaData, command.getContent());
        return new UploadResponse(uploadTrackingId);
    }
}
