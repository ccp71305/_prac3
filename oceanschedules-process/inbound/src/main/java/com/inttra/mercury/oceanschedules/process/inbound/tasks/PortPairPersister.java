package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;

@Slf4j
@Singleton
public class PortPairPersister {

    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;
    private final InformationLogger informationLogger;

    private String destinationPrefix;
    private String bucketName;
    private int schedulesPerFileLimit;

    @Inject

    public PortPairPersister(S3WorkspaceService s3WorkspaceService, OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration,
                             InformationLogger informationLogger) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesInboundProcessorConfiguration = oceanSchedulesInboundProcessorConfiguration;
        this.informationLogger = informationLogger;
    }

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    public boolean savePortPairByScacCode(Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode) {
        if (portPairSchedulesByScacCode != null) {
            bucketName = oceanSchedulesInboundProcessorConfiguration.getS3WorkspaceBucket();
            destinationPrefix = oceanSchedulesInboundProcessorConfiguration.getS3StagingPath();
            schedulesPerFileLimit = oceanSchedulesInboundProcessorConfiguration.getPortPairSchedulesPerFileLimit();
            List<String> fileNameList = new ArrayList<>();
            try {
                LocalDate localDate = LocalDate.now();
                portPairSchedulesByScacCode.entrySet().
                        parallelStream().
                        forEach(entry -> {
                            String key = entry.getKey();
                            List<PortPairSchedule> portPairSchedules = entry.getValue();
                            int count = 0;
                            List<PortPairSchedule> portPairSchedulesPartList = new ArrayList<>();
                            while (count < portPairSchedules.size()) {
                                if (count % schedulesPerFileLimit == 0) {
                                    if (portPairSchedulesPartList.size() > 0) {
                                        writeToS3(portPairSchedulesPartList, key, localDate, fileNameList);
                                    }
                                    portPairSchedulesPartList = new ArrayList<>();
                                }
                                portPairSchedulesPartList.add(portPairSchedules.get(count));
                                count++;
                            }
                            if (portPairSchedulesPartList.size() != 0) {
                                writeToS3(portPairSchedulesPartList, key, localDate, fileNameList);
                            }
                        });
                int expectedFileCount = calculateExpectedFileCount(portPairSchedulesByScacCode);
                if (fileNameList.size() != expectedFileCount) {
                    deleteFiles(fileNameList, bucketName);
                    return false;
                }
                return true;
            } catch (Exception e) {
                deleteFiles(fileNameList, bucketName);
                return false;
                //TODO Log Errors
            }
        }
        return false;
    }

    private void deleteFiles(List<String> fileNameList, String bucketName) {
        fileNameList.stream()
                .parallel()
                .forEach(fileName -> {
                    s3WorkspaceService.deleteObject(bucketName, fileName);
                });
    }

    private void writeToS3(List<PortPairSchedule> portPairSchedulesPartList, String key, LocalDate localDate, List<String> fileNameList) {
        try {
            String content = OBJECT_MAPPER.writeValueAsString(portPairSchedulesPartList);
            String destinationFileName = destinationPrefix + "/" + key + "/" + localDate + "/" + UUID.randomUUID() + ".json";
            s3WorkspaceService.putObject(bucketName, destinationFileName, content);
            fileNameList.add(destinationFileName);
        } catch (JsonProcessingException jsonProcessingException) {
            informationLogger.addMessage(String.format("Json Processing Exception for scac: %s", key));
            log.error(String.format("Json Processing Exception for scac: %s", key), jsonProcessingException);
        }
    }

    private int calculateExpectedFileCount(Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode) {
        int expectedFileCount = 0;
        for (Entry entry : portPairSchedulesByScacCode.entrySet()) {
            int size = ((List) entry.getValue()).size();
            int fileCount = (int) Math.ceil((double) size / schedulesPerFileLimit);
            informationLogger.addMessage(String.format("Number of files to be generated: %d for scac: %s", fileCount, entry.getKey()));
            log.info(String.format("Number of files to be generated: %d for scac: %s", fileCount, entry.getKey()));
            expectedFileCount += fileCount;
        }
        return expectedFileCount;
    }
}
