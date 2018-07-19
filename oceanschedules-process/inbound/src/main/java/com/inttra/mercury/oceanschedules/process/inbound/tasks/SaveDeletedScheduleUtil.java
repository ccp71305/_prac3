package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.ActionType;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Singleton
public class SaveDeletedScheduleUtil {

    private final InformationLogger informationLogger;
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Inject
    public SaveDeletedScheduleUtil(InformationLogger informationLogger,
                                   S3WorkspaceService s3WorkspaceService,
                                   OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration,
                                   NetworkParticipantServiceImpl networkParticipantServiceImpl) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesInboundProcessorConfiguration = oceanSchedulesInboundProcessorConfiguration;
        this.informationLogger = informationLogger;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
    }

    public void saveDeleteEdifactSchedule(List<EdifactSchedule> edifactSchedules) {
        Map<String, List<PortPairSchedule>> schedulesMarkedForDelete = new HashMap<>();
        edifactSchedules.forEach(edifactSchedule -> addPortPair(edifactSchedule.getScacCode(), edifactSchedule.getConveyanceReferenceNumber(), schedulesMarkedForDelete));
        saveToS3(schedulesMarkedForDelete);
    }

    public void saveDeleteAnsiSchedule(List<AnsiSchedule> ansiSchedules) {
        Map<String, List<PortPairSchedule>> schedulesMarkedForDelete = new HashMap<>();
        ansiSchedules.forEach(ansiSchedule -> addPortPair(ansiSchedule.getScacCode(), ansiSchedule.getConveyanceReferenceNumber(), schedulesMarkedForDelete));
        saveToS3(schedulesMarkedForDelete);
    }

    private void addPortPair(String scacCode, String conveyanceReferenceNumber, Map<String, List<PortPairSchedule>> schedulesMarkedForDelete) {
        if (validScacCode(scacCode) && !Strings.isNullOrEmpty(conveyanceReferenceNumber)) {
            List<PortPairSchedule> portPairSchedules = schedulesMarkedForDelete.computeIfAbsent(scacCode, k -> new ArrayList<>());
            PortPairSchedule portPairSchedule = new PortPairSchedule();
            portPairSchedule.setScacCode(scacCode);
            portPairSchedule.setConveyanceReferenceNumber(conveyanceReferenceNumber);
            portPairSchedule.setActionType(ActionType.CANCELLATION.getAttribute());
            portPairSchedules.add(portPairSchedule);
        }
    }

    private boolean validScacCode(String scacCode) {
        if (!Strings.isNullOrEmpty(scacCode)) {
            try {
                Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceImpl.getByScacCode(scacCode);
                return networkParticipantOptional.isPresent();
            } catch (Exception e) {
                log.error("Error retrieving Network Participant from network services", e);
                throw e;
            }
        }
        return false;
    }

    private void saveToS3(Map<String, List<PortPairSchedule>> schedulesMarkedForDelete) {
        String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String bucketName = oceanSchedulesInboundProcessorConfiguration.getS3WorkspaceBucket();
        String destinationPrefix = oceanSchedulesInboundProcessorConfiguration.getS3StagingPath();
        schedulesMarkedForDelete.forEach((scacCode, portPairs) -> {
            String destinationFileName = destinationPrefix + "/" + scacCode + "/" + processDate + "/" + UUID.randomUUID() + ".json";
            informationLogger.addInfoLog(String.format("Writing %d port pairs marked for delete to S3", portPairs.size()));
            try {
                String content = ObjectMapperUtil.toJsonString(portPairs);
                s3WorkspaceService.putObject(bucketName, destinationFileName, content);
            } catch (Exception e) {
                informationLogger.addErrorLog(String.format("Exception while writing port pairs to S3 for scac %s", scacCode));
            }
        });
    }

}
