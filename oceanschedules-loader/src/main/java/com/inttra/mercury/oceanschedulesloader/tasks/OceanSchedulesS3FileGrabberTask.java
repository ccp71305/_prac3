package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.AmazonClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.io.FileExistsException;
import com.inttra.mercury.oceanschedulesloader.config.S3Config;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * This class is used to manage copying objects from S3 to disk
 * and to backup those objects within the S3 bucket
 * This class assumes the S3 configuration object is not null
 * and all required fields are not null or empty
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {

    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private AmazonS3 s3Client;

    /**
     * Create S3 client
     * @throws ConfigurationException - Thrown when any exception is raised
     */
    public void initialize() throws ConfigurationException {
        try {
            s3Client = AmazonS3ClientBuilder.defaultClient();
            if (s3Client == null) {
                throw new ConfigurationException("AmazonS3ClientBuilder.defaultClient() returned null value");
            }
        } catch (Exception e) {
            throw new ConfigurationException("Error when creating S3 client", e);
        }
    }

    private File getAndDeleteFile(String path, String filename) throws IOException {
        File file = new File(path + "/" + filename);
        log.info("Deleting existing file (if it exists) {}", file.getAbsolutePath());
        Files.deleteIfExists(file.toPath());
        return file;

    }

    private void copyS3ObjectToFile(String s3BucketPath, String s3ObjectName, File destinationFile) throws IOException {
        log.info("Copying S3 object to file");
        try (InputStream s3ObjectInputStream = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent()) {
            Files.copy(s3ObjectInputStream, destinationFile.toPath());
        }
    }

    private String createBackupObjectName(String s3BucketPath, String s3ObjectName) {
        int counter = 0;
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        String dateString = sdf.format(new Date());
        String newObjectName = dateString + "-" + s3ObjectName;
        String expectedNewObjectName = dateString + "-" + s3ObjectName;
        while (s3Client.doesObjectExist(s3BucketPath, newObjectName)) {
            newObjectName = expectedNewObjectName + "-v" + (++counter);
        }
        return newObjectName;
    }

    private void renameS3ObjectWithCurrentDate(String s3BucketPath, String s3ObjectName) throws IOException {
        String backupObjectName = createBackupObjectName(s3BucketPath, s3ObjectName);
        log.info("Create backup copy of carrier data file with name {}", backupObjectName);
        s3Client.copyObject(s3BucketPath, s3ObjectName, s3BucketPath, backupObjectName);

        if (!s3Client.doesObjectExist(s3BucketPath, backupObjectName)) {
            throw new FileNotFoundException("Could not find backup S3 object -> " +  backupObjectName);
        }
        log.info("Deleting original S3 object -> {}", s3ObjectName);
        s3Client.deleteObject(s3BucketPath, s3ObjectName);
        if (s3Client.doesObjectExist(s3BucketPath, s3ObjectName)) {
            throw new FileExistsException("Delete object did not work. Found original S3 object -> " + s3ObjectName);
        }
    }

    /**
     * This method will:
     * - Copy S3 object to destination folder (as specified in S3 configuration)
     * - Create a backup copy of S3 object by appending the current date to object name
     * - Delete original S3 object
     * @param s3Config - S3 Configuration object
     * @throws AmazonClientException - Thrown when expected source object does not exist
     * @throws IOException - General file IO exception
     */
    public void downloadAndBackupS3ObjectToDisk(S3Config s3Config) throws AmazonClientException, IOException {
        final String s3BucketPath = s3Config.getS3BucketPath();
        final String fileStashLocation = s3Config.getFileStashLocation();
        final String s3ObjectName = s3Config.getS3OSCarrierDataObjectName();

        if (!s3Client.doesObjectExist(s3BucketPath, s3ObjectName)) {
            throw new AmazonClientException("Could not find carrier schedule file in the the s3 bucket '" + s3BucketPath + "' with object name '" + s3ObjectName + "'");
        }

        File existingFileLocation = getAndDeleteFile(fileStashLocation , s3ObjectName);

        copyS3ObjectToFile(s3BucketPath, s3ObjectName, existingFileLocation );

        renameS3ObjectWithCurrentDate(s3BucketPath, s3ObjectName);
    }
}
