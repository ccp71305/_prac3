package com.inttra.mercury.oceanschedules.process.inbound;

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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.ArrayList;
import java.util.UUID;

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
    private final PortPairPersister portPairPersister;

    @Inject
    public ScheduleProcessorTask(S3WorkspaceService s3WorkspaceService, JsonMapper jsonMapper,
                                 PortPairGenerator portPairGenerator, FormatServiceImpl formatServiceImpl,
                                 PortPairPersister portPairPersister) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.jsonMapper = jsonMapper;
        this.portPairGenerator = portPairGenerator;
        this.formatServiceImpl = formatServiceImpl;
        this.portPairPersister = portPairPersister;
    }

    public boolean process(List<Message> messages) {
        if (!messages.isEmpty()) {
            Message message = messages.get(0);
            try {
                boolean writeSuccessful = false;
                MetaData metaData = OBJECT_MAPPER.readValue(message.getBody(), MetaData.class);
                String bucketName = metaData.getBucket();
                String fileName = metaData.getFileName();
                String envelopeCode = getEnvelopeCode(metaData.getProjections().getFormatId());
                String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                List<CanonicalSchedule> canonicalSchedules = jsonMapper.getCanonicalObject(responseString, envelopeCode);
                if (canonicalSchedules != null && !canonicalSchedules.isEmpty()) {
                    Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalSchedules);
                    writeSuccessful = portPairPersister.savePortPairByScacCode(portPairSchedulesByScacCode);
                    return writeSuccessful;
                }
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
}
