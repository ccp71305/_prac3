package com.inttra.mercury.oceanschedules.process.loader.task;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ProcessStaging {
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public ProcessStaging(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                          S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    public void start() {
        final Instant processStartTimestamp = Instant.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy MM dd");
        final String processDate = formatter.format(processStartTimestamp);
        final String s3WorkspaceBucket = oceanSchedulesLoaderConfig.getS3WorkspaceBucket();
        final String stagingFolder = oceanSchedulesLoaderConfig.getS3StagingPath();
        final String releaseFolder = oceanSchedulesLoaderConfig.getS3CurrentPath();
        final String archiveFolder = oceanSchedulesLoaderConfig.getS3PreviousPath();

        checkReleaseFolderDates(s3WorkspaceBucket, releaseFolder, processDate, archiveFolder);
    }

    // Prevent reprocessing issues
    // Archive files found in the a process folder with the same date
    // (assume partially processed date for that day)
    private void checkReleaseFolderDates(String bucket, String releaseFolder, String processDate, String archiveFolder) {
        List<String> scacFolders = s3WorkspaceService.listSubFolders(bucket, releaseFolder);
        if (scacFolders == null || scacFolders.size() == 0) {
            log.warn("No SCAC folders found for s3://" + bucket + "/" + releaseFolder + "/");
            //TODO: raise warning with error notifciations
            return;
        }

        for (String carrierFolder : scacFolders) {
            archiveProcessedFiles(bucket, carrierFolder, processDate, bucket, archiveFolder);
        }
    }


    // Archiving files is performed by copying all files
    // then deleting copied files
    // May choose to just delete files in some future version
    private void archiveProcessedFiles(String fromBucket,
                                       String carrierFolder,
                                       String processDate,
                                       String toBucket,
                                       String toFolder) {

        String carrierDateFolder = carrierFolder + S3WorkspaceService.PREFIX_DELIMITER + processDate;
        List<S3ObjectSummary> carrierDateFiles = s3WorkspaceService.getS3Objects(fromBucket, carrierDateFolder);
        if (carrierDateFiles != null && carrierDateFiles.size() > 0) {
            List<String> filesToDelete = copyFiles(fromBucket, carrierDateFolder, toBucket, toFolder, carrierDateFiles);
            deleteFiles(carrierDateFolder, filesToDelete);
        }
    }

    private List<String> copyFiles(String fromBucket,
                                   String fromFolder,
                                   String toBucket,
                                   String toFolder,
                                   List<S3ObjectSummary> s3Objects) {
        List<String> copiedFiles = new ArrayList<>();
        if (s3Objects != null &&  s3Objects.size() > 0 ) {
            for (S3ObjectSummary s3Object : s3Objects) {
                String fromFile = s3Object.getKey();
                String toFile = fromFile.replace(fromFolder, toFolder);
                s3WorkspaceService.copyObject(fromBucket, fromFile, toBucket, toFile);
                copiedFiles.add(fromFile);
            }
        }
        return copiedFiles;
    }

    private void deleteFiles(String bucket,
                             List<String> filesToDelete) {
        for (String fileName : filesToDelete) {
            s3WorkspaceService.deleteObject(bucket, fileName);
        }
    }

}

