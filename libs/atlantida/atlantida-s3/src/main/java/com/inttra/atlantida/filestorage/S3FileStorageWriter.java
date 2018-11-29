package com.inttra.atlantida.filestorage;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

@Slf4j
@Singleton
public class S3FileStorageWriter implements FileStorageWriter {
    private final AmazonS3 s3Client;

    @Inject
    public S3FileStorageWriter(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    @Override
    public void put(FileAddress address, FileMetaData metaData, InputStream content) {
        s3Client.putObject(address.getBucket(), address.getPath(), content, objectMetaData(metaData));
    }

    private ObjectMetadata objectMetaData(FileMetaData fileMetaData) {
        ObjectMetadata objectMetadata = new ObjectMetadata();
        for (FileItemMetaAttribute pair : fileMetaData.getMetaData()) {
            objectMetadata.addUserMetadata(pair.getAttribute(), pair.getValue());
        }
        return objectMetadata;
    }
}
