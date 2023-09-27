package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.Message;
import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.InttraSchedulesMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ScheduleGeneratorProcessor {
    private final S3WorkspaceService s3WorkspaceService;
    private final PortPairGeneratorConfig config;
    private final Map<String, InttraSchedulesMapper> inttraSchedulesMappers;

    private final LocalDateTime interChangeDateTime;

    PreFetchElasticIndexer elasticPreFetchElasticIndexer;

    @Inject
    public ScheduleGeneratorProcessor(Set<InttraSchedulesMapper> inttraMappers, S3WorkspaceService s3WorkspaceService,
                                      PortPairGeneratorConfig config, PreFetchElasticIndexer elasticPreFetchElasticIndexer) {
        this.inttraSchedulesMappers = new HashMap<>();
        inttraMappers.forEach(inttraMapper -> {
            inttraMapper.getScacCodes().forEach(scac -> inttraSchedulesMappers.put(scac.toUpperCase(), inttraMapper));
        });
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
        LocalDateTime utcDateTime=LocalDateTime.now(ZoneId.of("UTC"));
        LocalDateTime endOfDay = LocalDateTime.of(utcDateTime.toLocalDate(), LocalTime.MAX);
        this.interChangeDateTime=endOfDay;
        this.elasticPreFetchElasticIndexer = elasticPreFetchElasticIndexer;
    }

    public void process(Message sqsMessage) throws ProcessingException {
        ExternalAPIResponse externalAPIResponse = null;
        log.info("PortPairGenerator process Start. SQS ID: {} ",sqsMessage.getMessageId());
        try {
            Set<InttraSchedule> inttraSchedules =null;
            externalAPIResponse = ObjectMapperUtil.fromJsonString(sqsMessage.getBody(), ExternalAPIResponse.class);
            InttraSchedulesMapper inttraSchedulesMapper = inttraSchedulesMappers.get(externalAPIResponse.getScac());
            if(inttraSchedulesMapper !=null ){
                inttraSchedules=inttraSchedulesMapper.createInttraSchedules(externalAPIResponse);
            }else{
                log.warn("No mapper defined for scac  {} ",externalAPIResponse.getScac() );
            }
            log.info("Processing SQS ID: {}, Schedule [ scac:{} ]",sqsMessage.getMessageId(),externalAPIResponse.getScac());
            if(inttraSchedules !=null && inttraSchedules.size()>0) {
                // Save inttra schedules to elastic for prefetch cache.
                elasticPreFetchElasticIndexer.updatePreFetchCache(inttraSchedules);
                log.info("InttraSchedules size for SQS ID : {} , SCAC:  {} ,Size : {}  ",sqsMessage.getMessageId(),externalAPIResponse.getScac(),inttraSchedules.size());
                List<PortPairSchedule> portPairSchedulesForUpload = inttraSchedules.stream().
                        flatMap(inttraSchedule -> createPortPairList(inttraSchedule,interChangeDateTime)
                                .stream()).collect(Collectors.toList());
                PutObjectResult uploadResult= sendToS3(portPairSchedulesForUpload, externalAPIResponse.getScac());
            }
            log.info("Processing Completed SQS ID: {},  scac:{}",sqsMessage.getMessageId(),externalAPIResponse.getScac());
        } catch (Exception e) {
            log.error("Failed to process INTTRA Schedule {}, cause {}", sqsMessage.getBody(), e.getMessage(),e);
            throw new ProcessingException(e);
        }finally {
            log.info("PortPairGenerator process Complete. SQS ID: {} ",sqsMessage.getMessageId());

        }
    }

    private PutObjectResult sendToS3(List<PortPairSchedule> portPairSchedules, String scacCode) {
        String processDate = LocalDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String content = ObjectMapperUtil.toJsonString(portPairSchedules);
        log.info("S3 File Content {} ",content);
        String destinationFileName = this.config.getOutboundPath() + "/" + scacCode + "/" + processDate + "/" + UUID.randomUUID() + ".json";
        log.info(String.format("Writing %d port pairs to S3 file {}", portPairSchedules.size()), destinationFileName);
        return s3WorkspaceService.putObject(config.getOutboundBucket(), destinationFileName, content);
    }

    private List<PortPairSchedule> createPortPairList(InttraSchedule inttraSchedule,LocalDateTime interChangeDateTime) {
        try {
            if (inttraSchedule.getLegs() == null || inttraSchedule.getLegs().isEmpty()) {
                return List.of(createSinglePortPair(inttraSchedule,interChangeDateTime));
            } else {
                List<PortPairSchedule> portPairSchedules = new ArrayList<>();
                for (int i = 0; i < inttraSchedule.getLegs().size(); i++) {
                    InttraLeg startLeg = inttraSchedule.getLegs().get(i);
                    for (int j = i; j < inttraSchedule.getLegs().size(); j++) {
                        InttraLeg endLeg = inttraSchedule.getLegs().get(j);
                        PortPairSchedule portPairSchedule = createPortPair(inttraSchedule, startLeg, endLeg, interChangeDateTime);
                        portPairSchedules.add(portPairSchedule);
                    }
                }
                return portPairSchedules;
            }
        } catch (Exception e) {
            log.error("Failed to create schedules for Scac: {} Origin Port: {}, Destination Port: {}",
                    inttraSchedule.getScac(),
                    inttraSchedule.getOriginUnloc(),
                    inttraSchedule.getDestinationUnloc(), e);
        }
        return Collections.emptyList();
    }

    private PortPairSchedule createSinglePortPair(InttraSchedule inttraSchedule,LocalDateTime utcDateTime) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(utcDateTime);
        portPairSchedule.setActionType(ActionType.REISSUE.getAttribute());
        portPairSchedule.setDocumentTimestamp(utcDateTime);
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
        portPairSchedule.setLoadPortActualDepartureIndicator(toBooleanDefaultIfNull(inttraSchedule.getOriginDepartureDateActual(),false));
        portPairSchedule.setLoadPortArrivalDate(inttraSchedule.getOriginArrivalDate());
        portPairSchedule.setLoadPortActualArrivalIndicator(toBooleanDefaultIfNull(inttraSchedule.getOriginArrivalDateActual(),false));

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE.getAttribute());
        portPairSchedule.setDestinationPortUnLocCode(inttraSchedule.getDestinationUnloc());
        portPairSchedule.setDestinationPortLocationId(inttraSchedule.getDestinationLocationId());
        portPairSchedule.setDestinationPortName(inttraSchedule.getDestinationCityName());
        portPairSchedule.setDestinationPortArrivalDate(inttraSchedule.getDestinationArrivalDate());
        portPairSchedule.setDestinationPortActualArrivalIndicator(toBooleanDefaultIfNull(inttraSchedule.getDestinationArrivalDateActual(),false));
        portPairSchedule.setDestinationPortDepartureDate(inttraSchedule.getDestinationDepartureDate());
        portPairSchedule.setDestinationPortActualDepartureIndicator(toBooleanDefaultIfNull(inttraSchedule.getDestinationDepartureDateActual(),false));
        portPairSchedule.setValidLloydsNumber(SharedUtil.isLloydsCodeValid(portPairSchedule.getLloydsNumber()));

        // set shortenedScheduleId and hashString;
        setScheduleId(portPairSchedule);
        return portPairSchedule;
    }


    public  boolean toBooleanDefaultIfNull(Boolean bool, boolean valueIfNull) {
        if (bool == null) {
            return valueIfNull;
        }
        return bool.booleanValue() ? true : false;
    }

    private PortPairSchedule createPortPair(InttraSchedule inttraSchedule, InttraLeg startLeg, InttraLeg endLeg, LocalDateTime interChangeDateTime) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(interChangeDateTime);
        portPairSchedule.setDocumentTimestamp(interChangeDateTime);
        portPairSchedule.setActionType(ActionType.REISSUE.getAttribute());
        portPairSchedule.setScacCode(inttraSchedule.getScac());

        portPairSchedule.setScacCode(inttraSchedule.getScac());
        portPairSchedule.setNetworkParticipantId(inttraSchedule.getNetworkParticipantId());
        portPairSchedule.setCarrierId(inttraSchedule.getCarrierId());
        portPairSchedule.setCompanyName(inttraSchedule.getCarrierName());
        portPairSchedule.setConveyanceReferenceNumber(inttraSchedule.getScac() +
                startLeg.getTransportName() +
                startLeg.getConveyanceNumber() +
                startLeg.getDepartureUnloc() +
                endLeg.getArrivalUnloc()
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
        portPairSchedule.setLoadPortActualDepartureIndicator(toBooleanDefaultIfNull(startLeg.getDepartureDepartureDateActual(),false));
        portPairSchedule.setLoadPortArrivalDate(startLeg.getDepartureArrivalDate());
        portPairSchedule.setLoadPortActualArrivalIndicator(startLeg.getDepartureArrivalDateActual());

        //TODO: Find out if this ok to default to Port Of Load
        portPairSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE.getAttribute());
        portPairSchedule.setDestinationPortUnLocCode(endLeg.getArrivalUnloc());
        portPairSchedule.setDestinationPortLocationId(endLeg.getArrivalLocationId());
        portPairSchedule.setDestinationPortName(endLeg.getArrivalCityName());
        portPairSchedule.setDestinationPortArrivalDate(endLeg.getArrivalArrivalDate());
        portPairSchedule.setDestinationPortActualArrivalIndicator(toBooleanDefaultIfNull(endLeg.getArrivalArrivalDateActual(),false));
        portPairSchedule.setDestinationPortDepartureDate(endLeg.getArrivalDepartureDate());
        portPairSchedule.setDestinationPortActualDepartureIndicator(toBooleanDefaultIfNull(endLeg.getArrivalDepartureDateActual(),false));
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
