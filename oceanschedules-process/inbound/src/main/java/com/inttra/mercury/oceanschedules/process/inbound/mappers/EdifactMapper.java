package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactDate;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactVoyage;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactDateFormat;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactQualifier;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactVoyageType;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;

@Slf4j
@Singleton
public class EdifactMapper extends InboundToCanonicalMapper {

    private static final String INVALID_NAD_CODE_QUALIFIER = "Invalid NAD code qualifier, skipping schedule";
    private static final String INVALID_NAD_RESPONSIBLE_AGENCY_CODE = "Invalid NAD responsible agency code";
    private static final String INVALID_LLOYDS_RESPONSIBLE_AGENCY_CODE = "Invalid Lloyds responsible agency code, skipping schedule";
    private static final String INVALID_VOYAGE_REFERENCE_TYPE = "Unknown voyage reference type was received: %s";

    private final Map<String, String> edifactActionTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> edifactPortTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, String> edifactDateTypeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    @Inject
    public EdifactMapper(NetworkParticipantServiceImpl networkParticipantServiceImpl,
                         GeographyService geographyService) {
        super(networkParticipantServiceImpl, geographyService);
        edifactActionTypeMap.put(EdifactActionType.CANCELLATION.getAttribute(), CanonicalActionType.CANCELLATION.getAttribute());
        edifactActionTypeMap.put(EdifactActionType.REPLACE.getAttribute(), CanonicalActionType.REPLACE.getAttribute());
        edifactActionTypeMap.put(EdifactActionType.ORIGINAL.getAttribute(), CanonicalActionType.ORIGINAL.getAttribute());
        edifactActionTypeMap.put(EdifactActionType.REISSUE.getAttribute(), CanonicalActionType.REISSUE.getAttribute());

        edifactPortTypeMap.put(EdifactPortType.PLACE_OF_RECEIPT.getAttribute(), CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
        edifactPortTypeMap.put(EdifactPortType.PORT_OF_LOADING.getAttribute(), CanonicalPortType.PORT_OF_LOAD.getAttribute());
        edifactPortTypeMap.put(EdifactPortType.PLACE_OF_DELIVERY.getAttribute(), CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
        edifactPortTypeMap.put(EdifactPortType.PORT_OF_DISCHARGE.getAttribute(), CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());

        edifactDateTypeMap.put(EdifactDateType.ESTIMATED_ARRIVAL_DATE.getAttribute(), CanonicalDateType.ESTIMATED_ARRIVAL_DATE.name());
        edifactDateTypeMap.put(EdifactDateType.ACTUAL_ARRIVAL_DATE.getAttribute(), CanonicalDateType.ACTUAL_ARRIVAL_DATE.name());
        edifactDateTypeMap.put(EdifactDateType.ESTIMATED_DEPARTURE_DATE.getAttribute(), CanonicalDateType.ESTIMATED_DEPARTURE_DATE.name());
        edifactDateTypeMap.put(EdifactDateType.ACTUAL_DEPARTURE_DATE.getAttribute(), CanonicalDateType.ACTUAL_DEPARTURE_DATE.name());
    }

    /**
     * Maps list of inbound Edifact schedules to a List of Canonical Schedules.
     * All business validations and default values will be applied.
     * Mapping/validation errors will be added to CanonicalSchedule.error element
     *
     * Each Edifact schedule will create a Canonical Schedule, unless an exception is thrown
     *
     * @param inboundSchedules - List of Edifact Schedules to be mapped into Canonical Schedules
     * @param interchangeId - Interchange ID of inbound file
     * @return - List of mapped Canonical Schedules
     */
    public List<CanonicalSchedule> mapToCanonical(List<EdifactSchedule> inboundSchedules, String interchangeId) {
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : inboundSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            canonicalSchedule.setInterchangeId(interchangeId);
            map().accept(edifactSchedule, canonicalSchedule);
            additionalValidations().accept(edifactSchedule, canonicalSchedule);
            canonicalSchedules.add(canonicalSchedule);
        }
        return canonicalSchedules;
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> map() {
        return (edifactSchedule, canonicalSchedule) -> {
            mapInterchangeTimestamp().accept(edifactSchedule.getInterchangeTimestamp(), canonicalSchedule);
            mapActionType(edifactActionTypeMap).accept(edifactSchedule.getActionType(), canonicalSchedule);
            mapConveyanceReferenceNumber().accept(edifactSchedule.getConveyanceReferenceNumber(), canonicalSchedule);
            mapCarrier().accept(edifactSchedule.getScacCode(), canonicalSchedule);

            if (!CanonicalActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType())) {
                mapEdifactDocumentTimestamp().accept(edifactSchedule.getDocumentDate(), canonicalSchedule);
                mapVesselOwner().accept(edifactSchedule.getVesselOwner(), canonicalSchedule);
                mapLloydsNumber().accept(edifactSchedule.getLloydsNumber(), canonicalSchedule);
                mapVesselName().accept(edifactSchedule.getVesselName(), canonicalSchedule);
                mapEdifactVoyageNumbers().accept(edifactSchedule.getVoyageNumbers(), canonicalSchedule);
                mapEdifactServiceName().accept(edifactSchedule.getServiceName(), canonicalSchedule);
                mapEdifactPorts().accept(edifactSchedule.getPorts(), canonicalSchedule);
                checkCanonicalPorts().accept(canonicalSchedule);
            }
        };
    }


    private BiConsumer<EdifactDate, CanonicalSchedule> mapEdifactDocumentTimestamp() {
        return (edifactDate, canonicalSchedule) -> {
            if (edifactDate == null) {
                log.warn(DOCUMENT_DATETIME_MISSING);
            } else {
                mapDocumentTimestamp().accept(edifactDate.getDateValue(), canonicalSchedule);
            }
        };
    }

    private BiConsumer<List<EdifactVoyage>, CanonicalSchedule> mapEdifactVoyageNumbers() {
        return (edifactVoyages, canonicalSchedule) -> {
            int voyageCnt = 0;
            int altVoyageCnt = 0;
            for (EdifactVoyage edifactVoyage : edifactVoyages) {
                if (edifactVoyage != null) {
                    String voyageType = edifactVoyage.getVoyageType();
                    if (EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageType)) {
                        voyageCnt++;
                        mapVoyageNumber().accept(edifactVoyage.getVoyageValue(), canonicalSchedule);
                    } else if (EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageType)) {
                        altVoyageCnt++;
                        mapAlternateVoyageNumber().accept(edifactVoyage.getVoyageValue(), canonicalSchedule);
                    } else {
                        log.warn(String.format(INVALID_VOYAGE_REFERENCE_TYPE, voyageType));
                    }
                }
            }
            if (voyageCnt > 1) {
                canonicalSchedule.addError(MULTIPLE_VOYAGE_NUMBER_PROVIDED);
            }
            if (altVoyageCnt > 1) {
                canonicalSchedule.addError(MULTIPLE_ALTERNATE_VOYAGE_NUMBER_PROVIDED);
            }
        };
    }

    private BiConsumer<List<String>, CanonicalSchedule> mapEdifactServiceName() {
        return (serviceNames, canonicalSchedule) -> {
            int serviceNameCount = 0;
            for (String serviceName : serviceNames) {
                serviceNameCount++;
                mapServiceName().accept(serviceName, canonicalSchedule);
            }
            if (serviceNameCount > 1) {
                log.warn(MULTIPLE_SERVICE_NAMES_PROVIDED);
            }
        };
    }

    private BiConsumer<List<EdifactPort>, CanonicalSchedule> mapEdifactPorts() {
        return (edifactPorts, canonicalSchedule) -> {
            if (edifactPorts == null) {
                canonicalSchedule.addError(PORTS_MISSING);
                return;
            }
            List<CanonicalPort> canonicalPorts = new ArrayList<>();
            for(EdifactPort edifactPort: edifactPorts) {
                if (edifactPort == null) {
                    canonicalSchedule.addError(PORT_MISSING);
                    continue;
                } else if (edifactPort.getLocResponsibleAgencyCode() != null &&
                        !EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactPort.getLocResponsibleAgencyCode())) {
                    canonicalSchedule.addError(INVALID_LOC_RESPONSIBLE_AGENCY_CODE);
                    continue;
                }
                CanonicalPort port = new CanonicalPort();
                mapPortType(edifactPortTypeMap, canonicalSchedule).accept(edifactPort.getPortType(), port);
                mapPortUnCode(canonicalSchedule).accept(edifactPort.getUnLocCode(), port);
                mapEdifactPortDates(canonicalSchedule).accept(edifactPort.getDates(), port);
                canonicalPorts.add(port);
            }
            canonicalSchedule.setPorts(canonicalPorts);
        };
    }

    private BiConsumer<List<EdifactDate>, CanonicalPort> mapEdifactPortDates(CanonicalSchedule canonicalSchedule) {
        return (edifactPortDates, canonicalPort) -> {
            if (edifactPortDates == null) {
                canonicalSchedule.addError(String.format(PORT_DATES_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
                return;
            }
            for(EdifactDate edifactPortDate: edifactPortDates) {
                if (edifactPortDate == null) {
                    canonicalSchedule.addError(String.format(PORT_DATE_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
                    continue;
                } else if (!EdifactDateFormat.CCYYMMDD.getAttribute().equalsIgnoreCase(edifactPortDate.getDateFormatId()) &&
                        !EdifactDateFormat.CCYYMMDDHHMM.getAttribute().equalsIgnoreCase(edifactPortDate.getDateFormatId())) {
                    canonicalSchedule.addError(String.format(INVALID_PORT_DATE_FORMAT_TYPE, edifactPortDate.getDateFormatId(), canonicalPort.getUnLocCode()));
                    continue;
                }
                mapPortDate(edifactPortDate.getDateType(), edifactPortDate.getDateValue(), edifactDateTypeMap, canonicalSchedule).accept(canonicalPort);
            }
        };
    }

    private BiConsumer<EdifactSchedule, CanonicalSchedule> additionalValidations() {
        return (edifactSchedule, canonicalSchedule) -> {
            if ((edifactSchedule.getNadCodeQualifier() == null) ||
                    (!EdifactQualifier.NAD_CODE_QUALIFIER.getAttribute().equalsIgnoreCase(edifactSchedule.getNadCodeQualifier()))) {
                canonicalSchedule.addError(INVALID_NAD_CODE_QUALIFIER);
            }
            if ((edifactSchedule.getLloydsResponsibleAgencyCode() == null) ||
                    (!EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getLloydsResponsibleAgencyCode()))) {
                canonicalSchedule.addError(INVALID_LLOYDS_RESPONSIBLE_AGENCY_CODE);
            }
            if ((edifactSchedule.getNadResponsibleAgencyCode() == null) ||
                    (!EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getNadResponsibleAgencyCode()))) {
                log.warn(INVALID_NAD_RESPONSIBLE_AGENCY_CODE);
            }
        };
    }
}
