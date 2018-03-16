package com.inttra.mercury.oceanschedules.process.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.inbound.PortPairValidation.validatePortPair;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
public class ScheduleProcessorTask {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final S3WorkspaceService s3WorkspaceService;
    private final JsonMapper jsonMapper;
    private final PortPairGenerator portPairGenerator;
    private final FormatServiceImpl formatServiceImpl;
    private String envelopeCode = null;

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
                envelopeCode = getEnvelopeCode(metaData.getProjections().getFormatId());
                String responseString = s3WorkspaceService.getContent(bucketName, fileName);
                List<CanonicalSchedule> canonicalSchedules = jsonMapper.getCanonicalObject(responseString, envelopeCode);
                Map<String, Set<PortPairSchedule>> portPairSchedules = new HashMap<>();
                portPairSchedules = createPortPairMap(portPairSchedules, canonicalSchedules);
                List<PortPairSchedule> portPairScheduleList = portPairSchedules.values().stream().flatMap(x -> x.stream()).collect(Collectors.toList());
                portPairScheduleList = validatePortPair(portPairScheduleList);
                Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = new HashMap<>();
                portPairSchedulesByScacCode = createPortPairByScacCode(portPairSchedulesByScacCode, portPairScheduleList);
                return true;
            } catch (Exception e) {
                //TODO Log Errors
            }
        }
        return false;
    }

    private String getEnvelopeCode(String formatId) {
        Optional<Format> formatOptional = formatServiceImpl.findFormat(formatId);
        formatOptional.ifPresent((Format format) -> {
            envelopeCode = format.getEnvelopeCode();
        });
        return envelopeCode;
    }

    private Map<String, Set<PortPairSchedule>> createPortPairMap(Map<String, Set<PortPairSchedule>> portPairSchedules,
                                                                 List<CanonicalSchedule> canonicalSchedules) throws IllegalAccessException, InvocationTargetException {
        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
            String scacCode = canonicalSchedule.getScacCode();
            String conveyanceReferenceNumber = canonicalSchedule.getConveyanceReferenceNumber();
            String key = scacCode + "_" + conveyanceReferenceNumber;
            portPairSchedules.put(key, portPairGenerator.getPortPairs(canonicalSchedule));
        }
        return portPairSchedules;
    }

    private Map<String, List<PortPairSchedule>> createPortPairByScacCode(Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode,
                                                                         List<PortPairSchedule> portPairScheduleList) {
        for (PortPairSchedule portPairSchedule : portPairScheduleList) {
            String scacCode = portPairSchedule.getScacCode();
            if (portPairSchedulesByScacCode.get(scacCode) == null) {
                portPairSchedulesByScacCode.put(scacCode, new ArrayList<>());
            }
            portPairSchedulesByScacCode.get(scacCode).add(portPairSchedule);
        }
        return portPairSchedulesByScacCode;
    }
}
