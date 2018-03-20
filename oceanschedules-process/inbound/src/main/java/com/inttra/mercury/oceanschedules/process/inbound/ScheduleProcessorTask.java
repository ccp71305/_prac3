package com.inttra.mercury.oceanschedules.process.inbound;

import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
public class ScheduleProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    private final S3WorkspaceService s3WorkspaceService;
    private final JsonMapper jsonMapper;
    private final PortPairGenerator portPairGenerator;
    private final FormatServiceImpl formatServiceImpl;

    @Inject
    public ScheduleProcessorTask(S3WorkspaceService s3WorkspaceService, JsonMapper jsonMapper, PortPairGenerator portPairGenerator, FormatServiceImpl formatServiceImpl) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.jsonMapper = jsonMapper;
        this.portPairGenerator = portPairGenerator;
        this.formatServiceImpl = formatServiceImpl;
    }

    public boolean process(List<Message> messages) {
        if (!messages.isEmpty()) {
            Message message = messages.get(0);
            try {
                MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                String bucketName = metaData.getBucket();
                String fileName = metaData.getFileName();
                String envelopeCode = getEnvelopeCode(metaData.getProjections().getFormatId());
                String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                List<CanonicalSchedule> canonicalSchedules = jsonMapper.getCanonicalObject(responseString, envelopeCode);
                Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalSchedules);
                boolean writeSuccessful = savePortPairByScacCode(portPairSchedulesByScacCode, bucketName);
                return writeSuccessful;
            } catch (Exception e) {
                //TODO Log Errors
            }
        }
        return false;
    }

    private String getEnvelopeCode(String formatId) {
        String envelopeCode = null;
        Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
        if (formatOptional.isPresent()) {
            envelopeCode = formatOptional.get().getEnvelopeCode();
        }
        return envelopeCode;
    }

    private boolean savePortPairByScacCode(Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode, String bucketName) {
        List<String> fileNameList = new ArrayList<>();
        try {
            LocalDate localDate = LocalDate.now();
            String destinationPrefix = "os/staging/";
            portPairSchedulesByScacCode.entrySet().
                    parallelStream().
                    forEach(entry -> {
                        try {
                            String key = entry.getKey();
                            String content = OBJECT_MAPPER.writeValueAsString(entry.getValue());
                            String destinationFileName = destinationPrefix + "/" + key + "/" + localDate + "/" + UUID.randomUUID() + ".txt";
                            s3WorkspaceService.putObject(bucketName, destinationFileName, content);
                            fileNameList.add(destinationFileName);
                        } catch (JsonProcessingException jsonProcessingException) {
                            //TODO Log Errors
                        }
                    });
            if (fileNameList.size() != portPairSchedulesByScacCode.keySet().size()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            fileNameList.stream()
                    .parallel()
                    .forEach(fileName -> {
                        s3WorkspaceService.deleteObject(bucketName, fileName);
                    });
            return false;
            //TODO Log Errors
        }
    }
}
