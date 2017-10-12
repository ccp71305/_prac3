package os_loader_review.tasks;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import lombok.extern.slf4j.Slf4j;
import os_loader_review.config.OceanSchedulesLoaderConfig;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 */
@Slf4j
public class OceanSchedulesS3FileGrabberTask {

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private boolean invalidStringValue(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            log.error("Missing value for {}",fieldName);
            return true;
        }
        return false;
    }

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

    public boolean downloadAndBackupS3ObjectToDisk(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();
        if (s3Client == null) {
            log.error("Could not create S3 client.");
            return false;
        }

        final String s3BucketPath = oceanSchedulesLoaderConfig.getS3Config().getS3BucketPath();
        final String fileStashLocation = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation();
        final String s3ObjectName = oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();
        if (invalidStringValue(s3BucketPath, "s3BucketPath") ||
                invalidStringValue(fileStashLocation, "fileStashLocation") ||
                invalidStringValue(s3ObjectName, "s3ObjectName")) {
            return false;
        }

        if (!s3Client.doesObjectExist(s3BucketPath, s3ObjectName)) {
            log.error("Could not find carrier schedule file in the the s3 bucket {} with object name {}", s3BucketPath , s3ObjectName);
            return false;
        }

        File existingFileLocation;
        if ((existingFileLocation = getAndDeleteFile(fileStashLocation , s3ObjectName))==null) {
            return  false;
        }

        if (!copyS3ObjectToFile(s3BucketPath, s3ObjectName, existingFileLocation,s3Client )) {
            return false;
        }

        return renameS3ObjectWithCurrentDate(s3BucketPath, s3ObjectName,  s3Client);
    }

}
