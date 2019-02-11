package com.inttra.atlantida.filestorage;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Map;

import static java.util.Collections.emptyList;

@Slf4j
@Singleton
public class S3FileStorageRangeReader implements FileStorageRangeReader {
    private final AmazonS3 s3Client;

    @Inject
    public S3FileStorageRangeReader(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    @Override
    public FileItem read(FileAddress fileAddress, long from, long to) {
        try {
            GetObjectRequest getObjectRequest = new GetObjectRequest(fileAddress.getBucket(), fileAddress.getPath())
                    .withRange(from, to);
            S3Object s3Object = s3Client.getObject(getObjectRequest);
            if (s3Object == null) {
                throw new UnableReadFileItemException("Cannot read file from storage");
            }
            return ImmutableFileItem.builder()
                    .address(fileAddress)
                    .content(readToString(s3Object.getObjectContent()))
                    .metaData(readMeta(s3Object.getObjectMetadata()))
                    .build();
        } catch (Exception e) {
            throw new UnableReadFileItemException("Cannot read file from storage");
        }
    }

    private FileMetaData readMeta(ObjectMetadata objectMetadata) {
        Map<String, String> metadata = objectMetadata.getUserMetadata();
        if (metadata != null && !metadata.isEmpty()) {
            ImmutableFileMetaData.Builder builder = ImmutableFileMetaData.builder();
            metadata.forEach((key, value) ->
                    builder.addMetaData(ImmutableFileItemMetaAttribute.builder()
                            .attribute(key)
                            .value(value)
                            .build()));
            return builder.build();
        }
        return ImmutableFileMetaData.builder()
                .metaData(emptyList())
                .build();
    }

    private String readToString(InputStream input) {
        try {
            return IOUtils.toString(input);
        } catch (Exception ex) {
            log.info("Unable to read input stream to string", ex);
            throw new UnableReadFileItemException("Unable to read input stream to string");
        }
    }
}
