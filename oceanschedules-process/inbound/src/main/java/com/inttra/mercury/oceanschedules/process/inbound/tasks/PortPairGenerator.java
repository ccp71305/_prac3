package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.base.Charsets;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.SerializationUtils;

import java.lang.reflect.InvocationTargetException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import static com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairValidation.validatePortPair;

@Slf4j
@Singleton
public class PortPairGenerator {

    private static final ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    private final InformationLogger informationLogger;
    private final S3WorkspaceService s3WorkspaceService;
    private final OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;

    @Inject
    public PortPairGenerator(InformationLogger informationLogger,
                             S3WorkspaceService s3WorkspaceService,
                             OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesInboundProcessorConfiguration = oceanSchedulesInboundProcessorConfiguration;
        this.informationLogger = informationLogger;

    }

    public void createPortPairs(List<CanonicalSchedule> canonicalSchedules) {
        if (canonicalSchedules == null || canonicalSchedules.size() == 0) {
            informationLogger.addWarnLog("There are no schedules to process");
            return;
        }
        String bucketName = oceanSchedulesInboundProcessorConfiguration.getS3WorkspaceBucket();
        String destinationPrefix = oceanSchedulesInboundProcessorConfiguration.getS3StagingPath();
        int schedulesPerFileLimit = oceanSchedulesInboundProcessorConfiguration.getPortPairSchedulesPerFileLimit();
        String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);

        Map<String, Map<String, CanonicalSchedule>> reducedCanonicalSchedules = removeDuplicateSchedule(canonicalSchedules);
        reducedCanonicalSchedules
                .keySet()
                .parallelStream()
                .forEach( scac -> {
                    Map<String, CanonicalSchedule> canonicalSchedulesMap = reducedCanonicalSchedules.get(scac);
                    List<PortPairSchedule> portPairs = new ArrayList<>();
                    canonicalSchedulesMap
                            .forEach((key, canonicalSchedule) -> {
                                try {
                                    List<PortPairSchedule> portPairList = getPortPairs(canonicalSchedule);
                                    portPairs.addAll(portPairList);
                                    informationLogger.addInfoLog(String.format("Added %d port pairs for schedule %s", portPairList.size(), key));
                                } catch (Exception e) {
                                    log.error("Could not create port pairs for schedule {}", key, e);
                                }
                                if (portPairs.size() >= schedulesPerFileLimit) {
                                    writeToS3(portPairs, scac, processDate, bucketName, destinationPrefix);
                                    portPairs.clear();
                                }
                            });
                    if (portPairs.size() > 0) {
                        writeToS3(portPairs, scac, processDate, bucketName, destinationPrefix);
                    }
                });
    }

    private Map<String, Map<String, CanonicalSchedule>> removeDuplicateSchedule(List<CanonicalSchedule> canonicalSchedules) {
        Map<String, Map<String, CanonicalSchedule>> canonicalSchedulePerScac = new HashMap<>();
        Map<String, CanonicalSchedule> canonicalScheduleMap;
        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
            String scacCode = canonicalSchedule.getScacCode();
            canonicalScheduleMap = canonicalSchedulePerScac.computeIfAbsent(scacCode, k -> new HashMap<>());
            String conveyanceReferenceNumber = canonicalSchedule.getConveyanceReferenceNumber();
            String key = scacCode + "_" + conveyanceReferenceNumber;
            if (canonicalScheduleMap.containsKey(key)) {
                informationLogger.addWarnLog(String.format("Found duplicate schedule for %s. Overwriting previous version", key));
            }
            canonicalScheduleMap.put(key, canonicalSchedule);
        }
        return canonicalSchedulePerScac;
    }

    private void writeToS3(List<PortPairSchedule> portPairs,
                             String scacCode,
                             String processDate,
                             String bucketName,
                             String destinationPrefix) {
        try {
            informationLogger.addInfoLog(String.format("Writing %d port pairs to S3", portPairs.size()));
            String content = OBJECT_MAPPER.writeValueAsString(portPairs);
            String destinationFileName = destinationPrefix + "/" + scacCode + "/" + processDate + "/" + UUID.randomUUID() + ".json";
            s3WorkspaceService.putObject(bucketName, destinationFileName, content);
        } catch (JsonProcessingException jsonProcessingException) {
            informationLogger.addErrorLog(String.format("Json Processing Exception for scac: %s", scacCode));
        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("Exception while writing port pairs to S3 for scac %s", scacCode));
        }
    }

    private List<PortPairSchedule> getPortPairs(CanonicalSchedule canonicalSchedule) throws IllegalAccessException, InvocationTargetException {
        List<CanonicalPort> loadPorts = new ArrayList<>();
        List<CanonicalPort> destinationPorts = new ArrayList<>();
        getCanonicalPortsByType(canonicalSchedule, loadPorts, destinationPorts);

        List<PortPairSchedule> portPairSchedules = new ArrayList<>(buildPortPairSchedules(canonicalSchedule, loadPorts, destinationPorts));
        portPairSchedules = validatePortPair(portPairSchedules, informationLogger);
        return  portPairSchedules;
    }

    private Set<PortPairSchedule> buildPortPairSchedules(CanonicalSchedule schedule,
                                                         List<CanonicalPort> loadPorts,
                                                         List<CanonicalPort> destinationPorts) throws IllegalAccessException, InvocationTargetException {
        //Copies all properties with same name from Canonical Schedule to Port Pair Schedule
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        BeanUtils.copyProperties(portPairSchedule, schedule);
        Set<PortPairSchedule> portPairSchedules = new HashSet<>();
        for (CanonicalPort origin : loadPorts) {
            if (origin.getDepartureDate() != null) {
                for (CanonicalPort destination : destinationPorts) {
                    PortPairSchedule portPairScheduleClone = SerializationUtils.clone(portPairSchedule);
                    setOriginPortPairScheduleValues(origin, portPairScheduleClone);
                    setDestinationPortPairScheduleValues(destination, portPairScheduleClone);
                    setScheduleId(portPairScheduleClone);
                    if (portPairSchedules.contains(portPairScheduleClone)) {
                        informationLogger.addErrorLog(String.format("Overwriting existing Port Pair %s", portPairScheduleClone.errorString()));
                    }
                    portPairSchedules.add(portPairScheduleClone);
                }
            }
        }
        return portPairSchedules;
    }

    private void setScheduleId(PortPairSchedule portPairScheduleClone) {
        String hashString = portPairScheduleClone.getCarrierId() + portPairScheduleClone.getVesselName() +
                portPairScheduleClone.getVoyageNumber() + portPairScheduleClone.getLoadPortLocationId() +
                portPairScheduleClone.getDestinationPortLocationId();
        HashCode md5 = Hashing.md5().hashString(hashString, Charsets.UTF_8);
        long shortenedScheduleId = md5.asLong() >>> 1;
        portPairScheduleClone.setShortenedScheduleId(shortenedScheduleId/100);
        portPairScheduleClone.setHashString(md5.toString());
    }

    private void setOriginPortPairScheduleValues(CanonicalPort origin, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setLoadPortType(origin.getPortType());
        portPairScheduleClone.setLoadPortUnLocCode(origin.getUnLocCode());
        portPairScheduleClone.setLoadPortLocationId(origin.getLocationId());
        portPairScheduleClone.setLoadPortName(origin.getName());
        portPairScheduleClone.setLoadPortDepartureDate(origin.getDepartureDate());
        portPairScheduleClone.setLoadPortActualDepartureIndicator(origin.getActualDepartureIndicator());
        portPairScheduleClone.setLoadPortArrivalDate(origin.getArrivalDate());
        portPairScheduleClone.setLoadPortActualArrivalIndicator(origin.getActualArrivalIndicator());
    }

    private void setDestinationPortPairScheduleValues(CanonicalPort destination, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setDestinationPortType(destination.getPortType());
        portPairScheduleClone.setDestinationPortUnLocCode(destination.getUnLocCode());
        portPairScheduleClone.setDestinationPortLocationId(destination.getLocationId());
        portPairScheduleClone.setDestinationPortName(destination.getName());
        portPairScheduleClone.setDestinationPortDepartureDate(destination.getDepartureDate());
        portPairScheduleClone.setDestinationPortActualDepartureIndicator(destination.getActualDepartureIndicator());
        portPairScheduleClone.setDestinationPortArrivalDate(destination.getArrivalDate());
        portPairScheduleClone.setDestinationPortActualArrivalIndicator(destination.getActualArrivalIndicator());
    }

    private void getCanonicalPortsByType(CanonicalSchedule schedule,
                                         List<CanonicalPort> loadPorts,
                                         List<CanonicalPort> destinationPorts) {
        if (schedule == null || loadPorts == null || destinationPorts == null) {
            return;
        }
        schedule.getPorts().forEach( port -> {
            String portType = port.getPortType();
            if (CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(portType) ||
                    CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(portType)) {
                loadPorts.add(port);
            } else if (CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(portType) ||
                    CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(portType)) {
                destinationPorts.add(port);
            }
        });
    }
}
