package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;

/**
 *
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    public void writeFileToDisk(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) throws
            IOException {
        final String s3BucketPath = oceanSchedulesLoaderConfig.getS3Config().getS3BucketPath();
        final String fileStashLocation = oceanSchedulesLoaderConfig.getS3Config().
                getFileStashLocation();
        final String s3ObjectName = oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();
        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();

//        final AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_1).build();
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        String dateString = sdf.format(new Date());

        File existingFileLocation = new File(fileStashLocation + "/" + s3ObjectName);
        Files.deleteIfExists(existingFileLocation.toPath());

        String processingFileName = dateString + "-" + s3ObjectName;

        if (!s3Client.doesObjectExist(s3BucketPath, s3ObjectName)) {
            log.error("No carrier schedule file found in the the s3 bucket " + s3BucketPath +
                    " with object name" + s3ObjectName);
            System.exit(1);
        }

        InputStream in = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent();
        Files.copy(in, existingFileLocation.toPath());

        s3Client.copyObject(s3BucketPath, s3ObjectName, s3BucketPath, processingFileName);
        s3Client.deleteObject(s3BucketPath, s3ObjectName);
    }

}
