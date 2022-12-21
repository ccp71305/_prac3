package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ScheduleGeneratorProcessor {
    private final S3WorkspaceService s3WorkspaceService;
    private final PortPairGeneratorConfig config;
    @Inject
    public ScheduleGeneratorProcessor(S3WorkspaceService s3WorkspaceService,
                                      PortPairGeneratorConfig config) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
    }

    public void process(Message sqsMessage) throws ProcessingException {
        InttraSchedule inttraSchedule = null;
        try {
            inttraSchedule = ObjectMapperUtil.fromJsonString(sqsMessage.getBody(), InttraSchedule.class);
            log.info("Processing SQS ID: {}, Inttra Schedule [ scac:{}, origin:{}, destination:{} ]",
                    sqsMessage.getMessageId(),
                    inttraSchedule.getScac(),
                    inttraSchedule.getOriginUnloc(),
                    inttraSchedule.getDestinationUnloc());

            // Apply any custom transformations
            List<PortPairSchedule> portPairSchedules = createPortPairList(inttraSchedule);
            sendToS3(portPairSchedules, inttraSchedule.getScac());

        } catch (Exception e) {
            log.error("Failed to process INTTRA Schedule {}, cause {}", sqsMessage.getBody(), e);
            throw new ProcessingException(e);
        }
    }

    private void sendToS3(List<PortPairSchedule> portPairSchedules, String scacCode) {
        String processDate = LocalDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String content = ObjectMapperUtil.toJsonString(portPairSchedules);
        String destinationFileName = this.config.getOutboundPath() + "/" + scacCode + "/" + processDate + "/" + UUID.randomUUID() + ".json";
        log.info(String.format("Writing %d port pairs to S3 file {}", portPairSchedules.size()), destinationFileName);
        s3WorkspaceService.putObject(config.getOutboundBucket(), destinationFileName, content);
    }

    private List<PortPairSchedule> createPortPairList(InttraSchedule inttraSchedule) {
        try {
            if (inttraSchedule.getLegs() == null || inttraSchedule.getLegs().isEmpty()) {
                return List.of(createSinglePortPair(inttraSchedule));
            } else {
                return inttraSchedule.getLegs()
                        .stream()
                        .flatMap(startLeg -> inttraSchedule.getLegs()
                                .stream()
                                .map(endLeg -> createPortPair(inttraSchedule, startLeg, endLeg)))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("Failed to create schedules for Scac: {} Origin Port: {}, Destination Port: {}",
                    inttraSchedule.getScac(),
                    inttraSchedule.getOriginUnloc(),
                    inttraSchedule.getDestinationUnloc(), e);
        }
        return Collections.emptyList();
    }

    private PortPairSchedule createSinglePortPair(InttraSchedule inttraSchedule) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(LocalDateTime.now(ZoneId.of("UTC")));
        portPairSchedule.setActionType(ActionType.REPLACE.getAttribute());
        portPairSchedule.setInterchangeTimestamp(LocalDateTime.now(ZoneId.of("UTC")));
        portPairSchedule.setScacCode(inttraSchedule.getScac());

        portPairSchedule.setScacCode(inttraSchedule.getScac());
        portPairSchedule.setNetworkParticipantId(inttraSchedule.getNetworkParticipantId());
        portPairSchedule.setCarrierId(inttraSchedule.getCarrierId());
        portPairSchedule.setCompanyName(inttraSchedule.getCarrierName());
        portPairSchedule.setConveyanceReferenceNumber(inttraSchedule.getScac() +
                inttraSchedule.getVesselName() +
                inttraSchedule.getVoyageNumber() +
                inttraSchedule.getOriginUnloc() +
                inttraSchedule.getDestinationUnloc()
        );
        // no vessel owner
        //portPairSchedule.setVesselOwner();
        portPairSchedule.setLloydsNumber(inttraSchedule.getImoNumber());
        portPairSchedule.setVesselName(inttraSchedule.getVesselName());
        portPairSchedule.setVoyageNumber(inttraSchedule.getVoyageNumber());

        // no alternateVoyageNumber owner
        //portPairSchedule.setAlternateVoyageNumber();
        portPairSchedule.setServiceName(inttraSchedule.getServiceName());

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setLoadPortType(PortType.PORT_OF_LOAD.getAttribute());
        portPairSchedule.setLoadPortUnLocCode(inttraSchedule.getOriginUnloc());
        portPairSchedule.setLoadPortLocationId(inttraSchedule.getOriginLocationId());
        portPairSchedule.setLoadPortName(inttraSchedule.getOriginCityName());
        portPairSchedule.setLoadPortDepartureDate(inttraSchedule.getOriginDepartureDate());
        portPairSchedule.setLoadPortActualDepartureIndicator(inttraSchedule.getOriginDepartureDateActual());
        portPairSchedule.setLoadPortArrivalDate(inttraSchedule.getOriginArrivalDate());
        portPairSchedule.setLoadPortActualArrivalIndicator(inttraSchedule.getOriginArrivalDateActual());

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE.getAttribute());
        portPairSchedule.setDestinationPortUnLocCode(inttraSchedule.getDestinationUnloc());
        portPairSchedule.setDestinationPortLocationId(inttraSchedule.getDestinationLocationId());
        portPairSchedule.setDestinationPortName(inttraSchedule.getDestinationCityName());
        portPairSchedule.setDestinationPortArrivalDate(inttraSchedule.getDestinationArrivalDate());
        portPairSchedule.setDestinationPortActualArrivalIndicator(inttraSchedule.getDestinationArrivalDateActual());
        portPairSchedule.setDestinationPortDepartureDate(inttraSchedule.getDestinationDepartureDate());
        portPairSchedule.setDestinationPortActualDepartureIndicator(inttraSchedule.getDestinationDepartureDateActual());
        portPairSchedule.setValidLloydsNumber(SharedUtil.isLloydsCodeValid(portPairSchedule.getLloydsNumber()));

        // set shortenedScheduleId and hashString;
        setScheduleId(portPairSchedule);
        return portPairSchedule;
    }
    private PortPairSchedule createPortPair(InttraSchedule inttraSchedule, InttraLeg startLeg, InttraLeg endLeg) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(LocalDateTime.now(ZoneId.of("UTC")));
        portPairSchedule.setActionType(ActionType.REPLACE.getAttribute());
        portPairSchedule.setInterchangeTimestamp(LocalDateTime.now(ZoneId.of("UTC")));
        portPairSchedule.setScacCode(inttraSchedule.getScac());

        portPairSchedule.setScacCode(inttraSchedule.getScac());
        portPairSchedule.setNetworkParticipantId(inttraSchedule.getNetworkParticipantId());
        portPairSchedule.setCarrierId(inttraSchedule.getCarrierId());
        portPairSchedule.setCompanyName(inttraSchedule.getCarrierName());
        portPairSchedule.setConveyanceReferenceNumber(inttraSchedule.getScac() +
                startLeg.getTransportName() +
                startLeg.getConveyanceNumber() +
                startLeg.getDepartureUnloc() +
                startLeg.getArrivalUnloc()
        );
        // no vessel owner
        //portPairSchedule.setVesselOwner();
        portPairSchedule.setLloydsNumber(startLeg.getTransportID());
        portPairSchedule.setVesselName(startLeg.getTransportName());
        portPairSchedule.setVoyageNumber(startLeg.getConveyanceNumber());

        // no alternateVoyageNumber owner
        //portPairSchedule.setAlternateVoyageNumber();
        portPairSchedule.setServiceName(startLeg.getServiceName());

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setLoadPortType(PortType.PORT_OF_LOAD.getAttribute());
        portPairSchedule.setLoadPortUnLocCode(startLeg.getDepartureUnloc());
        portPairSchedule.setLoadPortLocationId(startLeg.getDepartureLocationId());
        portPairSchedule.setLoadPortName(startLeg.getDepartureCityName());
        portPairSchedule.setLoadPortDepartureDate(startLeg.getDepartureDepartureDate());
        portPairSchedule.setLoadPortActualDepartureIndicator(startLeg.getDepartureDepartureDateActual());
        portPairSchedule.setLoadPortArrivalDate(startLeg.getDepartureArrivalDate());
        portPairSchedule.setLoadPortActualArrivalIndicator(startLeg.getDepartureArrivalDateActual());

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE.getAttribute());
        portPairSchedule.setDestinationPortUnLocCode(endLeg.getArrivalUnloc());
        portPairSchedule.setDestinationPortLocationId(endLeg.getArrivalLocationId());
        portPairSchedule.setDestinationPortName(endLeg.getArrivalCityName());
        portPairSchedule.setDestinationPortArrivalDate(endLeg.getArrivalArrivalDate());
        portPairSchedule.setDestinationPortActualArrivalIndicator(endLeg.getArrivalArrivalDateActual());
        portPairSchedule.setDestinationPortDepartureDate(endLeg.getArrivalDepartureDate());
        portPairSchedule.setDestinationPortActualDepartureIndicator(endLeg.getArrivalDepartureDateActual());
        portPairSchedule.setValidLloydsNumber(SharedUtil.isLloydsCodeValid(portPairSchedule.getLloydsNumber()));

        // set shortenedScheduleId and hashString;
        setScheduleId(portPairSchedule);
        return portPairSchedule;

    }
    private void setScheduleId(PortPairSchedule portPairScheduleClone) {
        String hashString = portPairScheduleClone.getCarrierId() + portPairScheduleClone.getVesselName() +
                portPairScheduleClone.getVoyageNumber() + portPairScheduleClone.getLoadPortLocationId() +
                portPairScheduleClone.getDestinationPortLocationId();

        HashCode md5HashCode = Hashing.md5().hashString(hashString, Charsets.UTF_8);
        long shortenedScheduleId = md5HashCode.asLong() >>> 1;
        portPairScheduleClone.setShortenedScheduleId(shortenedScheduleId/100);
        portPairScheduleClone.setHashString(md5HashCode.toString());

        // TODO: Consider using  MessageDigest
        /*
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            .....
        */
    }

}
