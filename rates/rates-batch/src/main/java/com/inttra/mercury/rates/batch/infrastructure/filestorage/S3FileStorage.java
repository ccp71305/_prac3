package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.filestorage.FileStorageRangeReader;
import com.inttra.atlantida.filestorage.FileStorageReader;
import com.inttra.atlantida.filestorage.FileStorageWriter;
import com.inttra.atlantida.filestorage.ImmutableFileAddress;
import com.inttra.atlantida.filestorage.ImmutableFileMetaData;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Slf4j
@Singleton
public class S3FileStorage implements FileStorage {
    private final FileStorageReader fileStorageReader;
    private final FileStorageWriter fileStorageWriter;
    private final FileStorageRangeReader fileStorageRangeReader;

    @Inject
    public S3FileStorage(FileStorageReader fileStorageReader,
                         FileStorageWriter fileStorageWriter,
                         FileStorageRangeReader fileStorageRangeReader) {
        this.fileStorageReader = fileStorageReader;
        this.fileStorageWriter = fileStorageWriter;
        this.fileStorageRangeReader = fileStorageRangeReader;
    }

    @Override
    public void put(String bucket, String path, String content) {
        ImmutableFileAddress fileAddress = ImmutableFileAddress.builder()
                .bucket(bucket)
                .path(path)
                .build();
        ImmutableFileMetaData metaData = ImmutableFileMetaData.builder()
                .build();
        fileStorageWriter.put(fileAddress, metaData, toInputStream(content));
    }


    @Timed
    @Override
    public String get(String bucket, String fileName) {
        ImmutableFileAddress fileAddress = ImmutableFileAddress.builder()
                .bucket(bucket)
                .path(fileName)
                .build();
        return fileStorageReader.read(fileAddress)
                .getContent();
    }

    @Override
    public String head(String bucket, String path, int sizeInBytes) {
        ImmutableFileAddress fileAddress = ImmutableFileAddress.builder()
                .bucket(bucket)
                .path(path)
                .build();
        return fileStorageRangeReader.read(fileAddress, 0, sizeInBytes)
                .getContent();
    }

    private InputStream toInputStream(String content) {
        return new ByteArrayInputStream(content.getBytes(com.amazonaws.util.StringUtils.UTF8));
    }
}
