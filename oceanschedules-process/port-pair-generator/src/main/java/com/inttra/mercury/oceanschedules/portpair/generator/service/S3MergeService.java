package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class S3MergeService {

    private final S3WorkspaceService s3WorkspaceService;

    private final PortPairGeneratorConfig config;

    private int targetFileCount = 150;

    @Inject
    public S3MergeService(S3WorkspaceService s3WorkspaceService, PortPairGeneratorConfig config) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
    }


    public void mergeFiles() {
        log.info("Starting File Merge process.");
        String processDate = LocalDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        List<CarrierConfig> carrierConfigs = config.getCarrierConfigs();
        carrierConfigs.stream().forEach(carrierConfig -> carrierConfig.getScacs().forEach(scac -> {
            try {
                long startTime = System.currentTimeMillis();
                String path = this.config.getOutboundPath() + "/" + scac + "/" + processDate;
                log.info("Processing S3 Path {}", path);
                List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(config.getOutboundBucket(), path);
                int fileCount = s3Objects.size();
                log.info("Number of files {} for path {} ", s3Objects.size(), path);
                if (fileCount > 0) {
                    int batchSize = 0;
                    if (fileCount < targetFileCount) {
                        log.info("File count {}  for path {} lower than target {} ", fileCount, path, targetFileCount);
                        batchSize = fileCount / 2;
                    } else {
                        batchSize = calculateBatchSize(s3Objects.size(), targetFileCount);
                    }
                    log.info("Batch Size {} ", batchSize);
                    List<List<S3ObjectSummary>> s3ObjectsPartionedList = Lists.partition(s3Objects, batchSize);
                    for (List<S3ObjectSummary> s3ObjectsList : s3ObjectsPartionedList) {
                        String fileContent = s3ObjectsList.parallelStream().map(s3ObjectSummary -> {
                            return s3WorkspaceService.getContent(s3ObjectSummary.getBucketName(), s3ObjectSummary.getKey());
                        }).map(content -> {
                            return content.replaceAll("(^\\[|\\]$)", "");
                        }).collect(Collectors.joining(","));
                        uploadS3File(scac, processDate, "[" + fileContent + "]");
                    }

                    log.info("Merge completed for path {} ", path);
                    log.info("Deleting files from path {}", path);

                    s3Objects.parallelStream().forEach(s3ObjectSummary -> {
                        s3WorkspaceService.deleteObject(s3ObjectSummary.getBucketName(), s3ObjectSummary.getKey());

                    });

                    log.info("Delete files completed for {} ", path);
                }
                long endTime = System.currentTimeMillis();
                log.info("Processing of s3 Path {} with file count {} completed in {} milliseconds", path, fileCount, (endTime - startTime));
            }catch (Exception e){
                log.error("Exception in merging files for scac {} .Exception {} ",scac,e.getMessage(),e);
            }
        }));
        log.info("File Merge process complete. Shutting Down.");
    }

    private void uploadS3File(String scac, String processDate, String uploadFileContent) {
        String destinationFileName = config.getStagingPath() + "/" + scac + "/" + processDate + "/" + UUID.randomUUID() + ".json";
        log.info("Uploading merged File {}", destinationFileName);
        s3WorkspaceService.putObject(config.getOutboundBucket(), destinationFileName, uploadFileContent);
    }


    private int calculateBatchSize(int fileCount, int targetFileCount) {
        int batchSize = fileCount / targetFileCount;
        if (batchSize == 1 && fileCount > 100) {
            batchSize = 20;
        }
        return batchSize;
    }


}
