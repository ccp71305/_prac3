package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.base.Charsets;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.SerializationUtils;

import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.stream.Collectors;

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
        LocalDate localDate = LocalDate.now();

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
                                    Set<PortPairSchedule> portPairSet = getPortPairs(canonicalSchedule);
                                    portPairs.addAll(portPairSet);
                                    informationLogger.addInfoLog(String.format("Added %d port pairs for schedule %s", portPairSet.size(), key));
                                } catch (Exception e) {
                                    log.error("Could not create port pairs for schedule {}", key, e);
                                }
                                if (portPairs.size() >= schedulesPerFileLimit) {
                                    writeToS3(portPairs, scac, localDate, bucketName, destinationPrefix);
                                    portPairs.clear();
                                }
                            });
                    if (portPairs.size() > 0) {
                        writeToS3(portPairs, scac, localDate, bucketName, destinationPrefix);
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
                             LocalDate localDate,
                             String bucketName,
                             String destinationPrefix) {
        try {
            informationLogger.addInfoLog(String.format("Writing %d port pairs to S3", portPairs.size()));
            String content = OBJECT_MAPPER.writeValueAsString(portPairs);
            String destinationFileName = destinationPrefix + "/" + scacCode + "/" + localDate + "/" + UUID.randomUUID() + ".json";
            s3WorkspaceService.putObject(bucketName, destinationFileName, content);
        } catch (JsonProcessingException jsonProcessingException) {
            informationLogger.addErrorLog(String.format("Json Processing Exception for scac: %s", scacCode));
        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("Exception while writing port pairs to S3 for scac %s", scacCode));
        }
    }

    public Map<String, List<PortPairSchedule>> createPortPairByScacCode(List<CanonicalSchedule> canonicalSchedules) throws IllegalAccessException, InvocationTargetException {
        Map<String, Set<PortPairSchedule>> portPairSchedules = new HashMap<>();
        informationLogger.addInfoLog(String.format("Creating Port Pairs From Schedules"));
        portPairSchedules = createPortPairMap(portPairSchedules, canonicalSchedules);
        List<PortPairSchedule> portPairScheduleList = portPairSchedules.values().stream().flatMap(x -> x.stream()).collect(Collectors.toList());
        informationLogger.addInfoLog(String.format("Port Pair Schedules before validation: %d", portPairScheduleList.size()));
        portPairScheduleList = validatePortPair(portPairScheduleList, informationLogger);
        informationLogger.addInfoLog(String.format("Port Pair Schedules after validation: %d", portPairScheduleList.size()));
        if (!portPairScheduleList.isEmpty()) {
            Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode = new HashMap<>();
            portPairSchedulesByScacCode = createPortPairByScacCode(portPairSchedulesByScacCode, portPairScheduleList);
            if (!portPairSchedulesByScacCode.isEmpty()) {
                return portPairSchedulesByScacCode;
            }
        }
        return null;
    }

    private Set<PortPairSchedule> getPortPairs(CanonicalSchedule canonicalSchedule) throws IllegalAccessException, InvocationTargetException {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        //Copies all properties with same name from Canonical Schedule to Port Pair Schedule
        BeanUtils.copyProperties(portPairSchedule, canonicalSchedule);
        Set<PortPairSchedule> portPairSchedules = new HashSet<>();
        Multimap<Port, Port> originDeparturePermutations = HashMultimap.create();
        Set<Port> portsSet = new LinkedHashSet<>(canonicalSchedule.getPorts());
        List<Port> ports = new ArrayList<>(portsSet);
        for (int i = 0; i < ports.size(); i++) {
            if (CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(ports.get(i).getPortType()) ||
                    (CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(ports.get(i).getPortType()))) {
                for (int c = i + 1; c < ports.size(); c++) {
                    if (CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(ports.get(c).getPortType()) ||
                            (CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(ports.get(c).getPortType()))) {
                        originDeparturePermutations.put(ports.get(i), ports.get(c));
                    }
                }
            }
        }
        buildPortPairSchedules(originDeparturePermutations, portPairSchedules, portPairSchedule);
        return portPairSchedules;
    }

    private void buildPortPairSchedules(Multimap<Port, Port> originDeparturePermutations, Set<PortPairSchedule> portPairSchedules, PortPairSchedule portPairSchedule) {
        if (originDeparturePermutations != null) {
            originDeparturePermutations.keySet().forEach((Port origin) -> {
                Collection<Port> destinationValues = originDeparturePermutations.get(origin);
                destinationValues.forEach((Port destination) -> {
                    PortPairSchedule portPairScheduleClone = SerializationUtils.clone(portPairSchedule);
                    setOriginPortPairScheduleValues(origin, portPairScheduleClone);
                    setDestinationPortPairScheduleValues(destination, portPairScheduleClone);
                    setScheduleId(portPairScheduleClone);
                    if (portPairSchedules.contains(portPairScheduleClone)) {
                        informationLogger.addErrorLog(String.format("Overwriting existing Port Pair %s", portPairScheduleClone.toString()));
                    }
                    portPairSchedules.add(portPairScheduleClone);
                });
            });
        }
    }

    private void setScheduleId(PortPairSchedule portPairScheduleClone) {
        String hashString = portPairScheduleClone.getCarrierId() + portPairScheduleClone.getVesselName() +
                portPairScheduleClone.getVoyageNumber() + portPairScheduleClone.getLoadPortLocationId() +
                portPairScheduleClone.getDestinationPortLocationId();
        HashCode md5 = Hashing.md5().hashString(hashString, Charsets.UTF_8);
        portPairScheduleClone.setShortenedScheduleId(md5.asLong() >>> 1);
        portPairScheduleClone.setHashString(md5.toString());
    }

    private void setOriginPortPairScheduleValues(Port origin, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setLoadPortType(origin.getPortType());
        portPairScheduleClone.setLoadPortUnLocCode(origin.getUnLocCode());
        portPairScheduleClone.setLoadPortLocationId(origin.getLocationId());
        portPairScheduleClone.setLoadPortName(origin.getName());
        portPairScheduleClone.setLoadPortDepartureDate(origin.getDepartureDate());
        portPairScheduleClone.setLoadPortActualDepartureIndicator(origin.getActualDepartureIndicator());
        portPairScheduleClone.setLoadPortArrivalDate(origin.getArrivalDate());
        portPairScheduleClone.setLoadPortActualArrivalIndicator(origin.getActualArrivalIndicator());
    }

    private void setDestinationPortPairScheduleValues(Port destination, PortPairSchedule portPairScheduleClone) {
        portPairScheduleClone.setDestinationPortType(destination.getPortType());
        portPairScheduleClone.setDestinationPortUnLocCode(destination.getUnLocCode());
        portPairScheduleClone.setDestinationPortLocationId(destination.getLocationId());
        portPairScheduleClone.setDestinationPortName(destination.getName());
        portPairScheduleClone.setDestinationPortDepartureDate(destination.getDepartureDate());
        portPairScheduleClone.setDestinationPortActualDepartureIndicator(destination.getActualDepartureIndicator());
        portPairScheduleClone.setDestinationPortArrivalDate(destination.getArrivalDate());
        portPairScheduleClone.setDestinationPortActualArrivalIndicator(destination.getActualArrivalIndicator());
    }

    private Map<String, Set<PortPairSchedule>> createPortPairMap(Map<String, Set<PortPairSchedule>> portPairSchedules,
                                                                 List<CanonicalSchedule> canonicalSchedules) throws IllegalAccessException, InvocationTargetException {
        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
            String scacCode = canonicalSchedule.getScacCode();
            String conveyanceReferenceNumber = canonicalSchedule.getConveyanceReferenceNumber();
            String key = scacCode + "_" + conveyanceReferenceNumber;
            if (portPairSchedules.containsKey(key)) {
                informationLogger.addWarnLog(String.format("Overwriting existing Conveyance Reference Number %s", key));
            }
            portPairSchedules.put(key, getPortPairs(canonicalSchedule));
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
