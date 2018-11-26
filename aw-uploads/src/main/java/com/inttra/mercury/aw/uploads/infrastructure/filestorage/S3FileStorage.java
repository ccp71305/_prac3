package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.retrying.RetryablePredicate;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
class S3FileStorage implements FileStorage {
    private final AmazonS3 s3Client;

    @Inject
    S3FileStorage(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    @Override
    public void put(FileStorageItemAddress address, FileStorageItemMetaData metaData, InputStream content) {
        try {
            ObjectMetadata objectMetadata = objectMetaDataFrom(metaData);
            s3Client.putObject(address.getBucket(), address.getPath(), content, objectMetadata);
        } catch (SdkClientException e) {
            if (!RetryablePredicate.isRetryable(e)) {
                String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'",
                        address.getBucket(), address.getPath());
                throw new RuntimeException(errorMessage, e);
            }
            throw e;
        }
    }

    @Timed
    @Override
    public FileStorageItem get(FileStorageItemAddress fileStorageItemAddress) {
        try {
            log.info("Started downloading object: {}/{}", fileStorageItemAddress.getBucket(),
                    fileStorageItemAddress.getPath());

            S3Object s3object = s3Client.getObject(
                    new GetObjectRequest(fileStorageItemAddress.getBucket(), fileStorageItemAddress.getPath()));
            String content = read(s3object.getObjectContent());

            return FileStorageItem.builder()
                    .address(fileStorageItemAddress)
                    .metaData(fileStorageItemMetaDataFrom(s3object.getObjectMetadata()))
                    .content(content)
                    .build();
        } catch (SdkClientException e) {
            log.error("Cannot download s3 file.", e);
            if (!RetryablePredicate.isRetryable(e)) {
                throw new RuntimeException(String.format("Unable read object: %s/%s",
                        fileStorageItemAddress.getBucket(), fileStorageItemAddress.getPath()), e);
            }
            throw e;
        }
    }

    private ObjectMetadata objectMetaDataFrom(FileStorageItemMetaData fileStorageItemMetaData) {
        ObjectMetadata metaData = new ObjectMetadata();
        fileStorageItemMetaData.getMetaData()
                .forEach(pair -> metaData.addUserMetadata(pair.getAttribute(), pair.getValue()));
        return metaData;
    }

    private FileStorageItemMetaData fileStorageItemMetaDataFrom(ObjectMetadata objectMetadata) {
        List<AttributeValuePair> metaData = objectMetadata.getUserMetadata().entrySet().stream()
                .map(entry -> new AttributeValuePair(entry.getKey(), entry.getValue()))
                .collect(toList());
        return FileStorageItemMetaData.builder()
                .metaData(metaData)
                .build();
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            log.error("Cannot read file.", e);
            throw new RuntimeException("Unable to read S3 object due too unexpected I/O error", e);
        }
    }
}
