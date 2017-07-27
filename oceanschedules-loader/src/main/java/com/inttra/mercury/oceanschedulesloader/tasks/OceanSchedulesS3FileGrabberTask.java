package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

/**
 *
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {

    public void writeFileToDisk(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) throws IOException {
        final String s3BucketPath = oceanSchedulesLoaderConfig.getS3Config().getS3BucketPath();
        final String fileStashLocation = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation();
        final String s3ObjectName = oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();
        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();

//        final AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_1).build();

        File file = new File(fileStashLocation + "/" + s3ObjectName);
        Files.deleteIfExists(file.toPath());

        InputStream in = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent();
        Files.copy(in, file.toPath());
    }

}
