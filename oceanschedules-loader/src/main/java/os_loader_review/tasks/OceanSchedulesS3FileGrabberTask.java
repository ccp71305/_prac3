package os_loader_review.tasks;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import os_loader_review.config.S3Config;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * This class is used to manage copying objects from S3 to disk
 * and to backup those objects within the S3 bucket
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private File getAndDeleteFile(String path, String filename){
        File file = new File(path + "/" + filename);
        try {
            Files.deleteIfExists(file.toPath());
            return file;
        } catch (IOException e) {
            log.error("Error while attempting to delete {}", file.getAbsolutePath(),e);
        }
        return null;
    }

    private boolean copyS3ObjectToFile(String s3BucketPath,String s3ObjectName, File destinationFile, AmazonS3 s3Client) {
        try {
            InputStream in = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent();
            if (in != null) {
                Files.copy(in, destinationFile.toPath());
                return true;
            } else {
                log.error("Could not create input stream for S3 Object {} within bucket {}", s3ObjectName, s3BucketPath);
            }
        } catch (IOException e) {
            log.error("Error while copying S3 Object {} to destination file {}", s3ObjectName, destinationFile.getAbsolutePath(), e);
        }
        return false;
    }

    private boolean renameS3ObjectWithCurrentDate(String s3BucketPath, String s3ObjectName,  AmazonS3 s3Client) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        String dateString = sdf.format(new Date());
        String processingFileName = dateString + "-" + s3ObjectName;

        s3Client.copyObject(s3BucketPath, s3ObjectName, s3BucketPath, processingFileName);
        if (!s3Client.doesObjectExist(s3BucketPath, processingFileName)) {
            log.error("Could not copy S3 object {} to object {}", s3ObjectName, processingFileName);
            return false;
        }

        s3Client.deleteObject(s3BucketPath, s3ObjectName);
        return true;
    }

    /**
     * This method will
     * - Copy S3 object to destination folder (as specified in configuration object)
     * - Create a backup copy of S3 object by appending the current date to object name
     * - Delete original S3 object
     * @param s3Config - S3 Configuration object
     * @return
     */
    public boolean downloadAndBackupS3ObjectToDisk(S3Config s3Config) {
        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();
        if (s3Client == null) {
            log.error("Could not create S3 client.");
            return false;
        }

        final String s3BucketPath = s3Config.getS3BucketPath();
        final String fileStashLocation = s3Config.getOsCarrierDataFileStashLocation();
        final String s3ObjectName = s3Config.getS3OSCarrierDataObjectName();

        if (!s3Client.doesObjectExist(s3BucketPath, s3ObjectName)) {
            log.error("Could not find carrier schedule file in the the s3 bucket {} with object name {}", s3BucketPath , s3ObjectName);
            return false;
        }

        File existingFileLocation;
        if ((existingFileLocation = getAndDeleteFile(fileStashLocation , s3ObjectName))== null) {
            return  false;
        }

        if (!copyS3ObjectToFile(s3BucketPath, s3ObjectName, existingFileLocation,s3Client )) {
            return false;
        }

        return renameS3ObjectWithCurrentDate(s3BucketPath, s3ObjectName,  s3Client);
    }

}
