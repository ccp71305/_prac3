package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.regions.Region;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;

import java.io.*;
import java.nio.file.Files;

/**
 *
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {
    private final AmazonS3 s3Client;
    private final String s3BucketPath;
    private final String s3ObjectName;
    private final String fileStashLocation;

    public OceanSchedulesS3FileGrabberTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.s3BucketPath = oceanSchedulesLoaderConfig.getS3Config().getS3BucketPath();
        this.fileStashLocation = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation();
        this.s3ObjectName = oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();
        s3Client = AmazonS3ClientBuilder.defaultClient();
    }

    public void writeFileToDisk() throws IOException {
        File file = new File(fileStashLocation + s3ObjectName);
        Files.deleteIfExists(file.toPath());

        InputStream in = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent();
        Files.copy(in, file.toPath());
    }

}
