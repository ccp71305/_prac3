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
import com.inttra.mercury.oceanschedules.process.inbound.models.InboundReport;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.SerializationUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.BiPredicate;

import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPairPredicates.buildPortPairScheduleValidator;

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

    public void createAndSavePortPairs(String processDate, List<CanonicalSchedule> canonicalSchedules) {
        BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator = buildPortPairScheduleValidator(processDate, informationLogger);
        String bucketName = oceanSchedulesInboundProcessorConfiguration.getS3WorkspaceBucket();
        String destinationPrefix = oceanSchedulesInboundProcessorConfiguration.getS3StagingPath();
        int schedulesPerFileLimit = oceanSchedulesInboundProcessorConfiguration.getPortPairSchedulesPerFileLimit();
        Map<String, List<PortPairSchedule>> portPairsByScac = new HashMap<>();
        canonicalSchedules
                .forEach( canonicalSchedule -> {
                    String scacCode = canonicalSchedule.getScacCode();
                    String key = scacCode + "_" + canonicalSchedule.getConveyanceReferenceNumber();
                    try {
                        List<PortPairSchedule> newPortPairs = createPortPairList(canonicalSchedule, processDate, portPairScheduleValidator);
                        log.info("Created {} port pairs from Conveyance Reference Number {}", newPortPairs.size(), key);
                        List<PortPairSchedule> portPairs = portPairsByScac.getOrDefault(scacCode, new ArrayList<>());
                        portPairs.addAll(newPortPairs);
                        if (portPairs.size() >= schedulesPerFileLimit) {
                            writeToS3(portPairs, scacCode, processDate, bucketName, destinationPrefix);
                            portPairs.clear();
                        }
                        portPairsByScac.put(scacCode, portPairs);
                    } catch (Exception e) {
                        log.error("Could not create port pairs for schedule {}", key, e);
                    }
                });
        portPairsByScac
                .entrySet()
                .parallelStream()
                .forEach( entry -> {
                    String scacCode = entry.getKey();
                    List<PortPairSchedule> portPairs = entry.getValue();
                    if (portPairs != null && portPairs.size() > 0) {
                        writeToS3(portPairs, scacCode, processDate, bucketName, destinationPrefix);
                    }
                });
    }

    private void writeToS3(List<PortPairSchedule> portPairs,
                             String scacCode,
                             String processDate,
                             String bucketName,
                             String destinationPrefix) {
        try {
            String content = OBJECT_MAPPER.writeValueAsString(portPairs);
            String destinationFileName = destinationPrefix + "/" + scacCode + "/" + processDate + "/" + UUID.randomUUID() + ".json";
            log.info(String.format("Writing %d port pairs to S3 file {}", portPairs.size()), destinationFileName);
            s3WorkspaceService.putObject(bucketName, destinationFileName, content);
        } catch (JsonProcessingException jsonProcessingException) {
            log.error(String.format("JSON Processing Exception for scac: %s", scacCode));
        } catch (Exception e) {
            log.info(String.format("Exception while writing port pairs to S3 for scac %s", scacCode));
        }
    }

    private List<PortPairSchedule> createPortPairList(CanonicalSchedule canonicalSchedule,
                                                      String processDate,
                                                      BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator) throws IllegalAccessException, InvocationTargetException {
        List<PortPairSchedule> portPairs = new ArrayList<>();
        if (CanonicalActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType())) {
            portPairs.add(createCancelledPortPair(canonicalSchedule));
        } else {
            portPairs.addAll(createPortPair(canonicalSchedule, processDate, portPairScheduleValidator));
        }
        return portPairs;
    }

    private PortPairSchedule createCancelledPortPair(CanonicalSchedule canonicalSchedule) {
        PortPairSchedule portPairSchedule = new PortPairSchedule();
        portPairSchedule.setInterchangeTimestamp(canonicalSchedule.getInterchangeTimestamp());
        portPairSchedule.setDocumentTimestamp(canonicalSchedule.getDocumentTimestamp());
        portPairSchedule.setScacCode(canonicalSchedule.getScacCode());
        portPairSchedule.setNetworkParticipantId(canonicalSchedule.getNetworkParticipantId());
        portPairSchedule.setCarrierId(canonicalSchedule.getCarrierId());
        portPairSchedule.setCompanyName(canonicalSchedule.getCompanyName());
        portPairSchedule.setConveyanceReferenceNumber(canonicalSchedule.getConveyanceReferenceNumber());
        portPairSchedule.setActionType(canonicalSchedule.getActionType());
        return portPairSchedule;
    }

    private List<PortPairSchedule> createPortPair(CanonicalSchedule canonicalSchedule,
                                                  String processDate,
                                                  BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator) throws IllegalAccessException, InvocationTargetException {
        List<CanonicalPort> loadPorts = new ArrayList<>();
        List<CanonicalPort> destinationPorts = new ArrayList<>();
        getCanonicalPortsByType(canonicalSchedule, loadPorts, destinationPorts);
        return new ArrayList<>(buildPortPairSchedules(canonicalSchedule, loadPorts, destinationPorts, processDate, portPairScheduleValidator));
    }

    private Set<PortPairSchedule> buildPortPairSchedules(CanonicalSchedule canonicalSchedule,
                                                         List<CanonicalPort> loadPorts,
                                                         List<CanonicalPort> destinationPorts,
                                                         String processDate,
                                                         BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator) throws IllegalAccessException, InvocationTargetException {
        Set<PortPairSchedule> portPairSchedules = new HashSet<>();
        if (loadPorts.size() == 0 && destinationPorts.size() == 0) {
            InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, "No origin or destination ports were found");
        } else if (loadPorts.size() == 0) {
            logMissingPort(canonicalSchedule, destinationPorts, processDate, "No origin for destination port %s");
        } else if (destinationPorts.size() == 0) {
            logMissingPort(canonicalSchedule, loadPorts, processDate, "No destination for origin port %s");
        } else {
            if (canonicalSchedule.getErrors().size() > 0) {
                logFailedSchedule(canonicalSchedule, loadPorts, destinationPorts, processDate);
            } else {
                List<CanonicalPort> validOriginPorts = getValidOriginPorts(canonicalSchedule, loadPorts, destinationPorts, processDate);
                List<CanonicalPort> validDestinationPorts = getValidDestinationPorts(canonicalSchedule, loadPorts, destinationPorts, processDate);
                portPairSchedules.addAll(createValidPortPairs(canonicalSchedule, validOriginPorts, validDestinationPorts, portPairScheduleValidator));
            }
        }
        return portPairSchedules;
    }

    private List<CanonicalPort> getValidOriginPorts(CanonicalSchedule canonicalSchedule,
                                                    List<CanonicalPort> loadPorts,
                                                    List<CanonicalPort> destinationPorts,
                                                    String processDate) {
        List<CanonicalPort> validOriginPorts = new ArrayList<>();
        for (CanonicalPort originPort : loadPorts) {
            if (originPort.getErrors().size() > 0) {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, originPort.getErrors());
                for (CanonicalPort destinationPort : destinationPorts) {
                    InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, String.format("%s -> %s port pair not created due to Origin Port Errors", originPort.getUnLocCode(), destinationPort.getUnLocCode()));
                }
            } else {
                validOriginPorts.add(originPort);
            }
        }
        return validOriginPorts;
    }

    private List<CanonicalPort> getValidDestinationPorts(CanonicalSchedule canonicalSchedule,
                                                         List<CanonicalPort> loadPorts,
                                                         List<CanonicalPort> destinationPorts,
                                                         String processDate) {
        List<CanonicalPort> validDestinationPorts = new ArrayList<>();
        for (CanonicalPort destinationPort : destinationPorts) {
            if (destinationPort.getErrors().size() > 0) {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, destinationPort.getErrors());
                for (CanonicalPort originPort : loadPorts) {
                    InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, String.format("%s -> %s port pair not created due to Destination Port Errors", originPort.getUnLocCode(), destinationPort.getUnLocCode()));
                }
            } else {
                validDestinationPorts.add(destinationPort);
            }
        }
        return validDestinationPorts;
    }

    private Set<PortPairSchedule> createValidPortPairs(CanonicalSchedule canonicalSchedule,
                                                       List<CanonicalPort> validOriginPorts,
                                                       List<CanonicalPort> validDestinationPorts,
                                                       BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator) throws IllegalAccessException, InvocationTargetException {
        Set<PortPairSchedule> portPairSchedules = new HashSet<>();
        if (validOriginPorts.size() > 0 && validDestinationPorts.size() > 0) {
            PortPairSchedule portPairSchedule = new PortPairSchedule();
            //Copies all properties with same name from Canonical Schedule to Port Pair Schedule
            BeanUtils.copyProperties(portPairSchedule, canonicalSchedule);
            for (CanonicalPort originPort : validOriginPorts) {
                for (CanonicalPort destinationPort : validDestinationPorts) {
                    PortPairSchedule portPairScheduleClone = SerializationUtils.clone(portPairSchedule);
                    setOriginPortPairScheduleValues(originPort, portPairScheduleClone);
                    setDestinationPortPairScheduleValues(destinationPort, portPairScheduleClone);
                    setScheduleId(portPairScheduleClone);
                    if (portPairScheduleValidator.test(canonicalSchedule, portPairScheduleClone)) {
                        portPairSchedules.add(portPairScheduleClone);
                    }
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

    private void getCanonicalPortsByType(CanonicalSchedule canonicalSchedule,
                                         List<CanonicalPort> loadPorts,
                                         List<CanonicalPort> destinationPorts) {
        canonicalSchedule.getPorts().forEach( port -> {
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

    private void logMissingPort(CanonicalSchedule canonicalSchedule,
                                List<CanonicalPort> canonicalPorts,
                                String processDate,
                                String errorMessage) {
        for (CanonicalPort port : canonicalPorts) {
            InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, String.format(errorMessage, port.getUnLocCode()));
        }
    }

    private void logFailedSchedule(CanonicalSchedule canonicalSchedule,
                                   List<CanonicalPort> loadPorts,
                                   List<CanonicalPort> destinationPorts,
                                   String processDate) {
        InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, canonicalSchedule.getErrors());
        for (CanonicalPort origin : loadPorts) {
            for (CanonicalPort destination : destinationPorts) {
                InboundReport.writeReport(processDate, canonicalSchedule, informationLogger, String.format("%s -> %s port pair not created due to Canonical Errors", origin.getUnLocCode(), destination.getUnLocCode()));
            }
        }
    }
}
