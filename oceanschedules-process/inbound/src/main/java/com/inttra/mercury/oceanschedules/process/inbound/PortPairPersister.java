package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Singleton
public class PortPairPersister {

    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;

    @Inject
    public PortPairPersister(S3WorkspaceService s3WorkspaceService, OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesInboundProcessorConfiguration = oceanSchedulesInboundProcessorConfiguration;
    }

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    public boolean savePortPairByScacCode(Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode) {
        if (portPairSchedulesByScacCode != null) {
            String bucketName = oceanSchedulesInboundProcessorConfiguration.getS3WorkspaceBucket();
            String destinationPrefix = oceanSchedulesInboundProcessorConfiguration.getS3PortPairDestinationPrefix();
            List<String> fileNameList = new ArrayList<>();
            try {
                LocalDate localDate = LocalDate.now();
                portPairSchedulesByScacCode.entrySet().
                        parallelStream().
                        forEach(entry -> {
                            try {
                                String key = entry.getKey();
                                String content = OBJECT_MAPPER.writeValueAsString(entry.getValue());
                                String destinationFileName = destinationPrefix + "/" + key + "/" + localDate + "/" + UUID.randomUUID() + ".json";
                                s3WorkspaceService.putObject(bucketName, destinationFileName, content);
                                fileNameList.add(destinationFileName);
                            } catch (JsonProcessingException jsonProcessingException) {
                                //TODO Log Errors
                            }
                        });
                if (fileNameList.size() != portPairSchedulesByScacCode.keySet().size()) {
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
}
