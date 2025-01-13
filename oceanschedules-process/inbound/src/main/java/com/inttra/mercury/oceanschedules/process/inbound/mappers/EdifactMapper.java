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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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
     * Maps string content, which contains a list of inbound Edifact schedules in JSON format.
     * To a list of Canonical Schedules, applying all business validations and default values
     * Mapping/validation errors will be added to CanonicalSchedule.errors element
     *
     * Each Edifact schedule will create a Canonical Schedule, unless an exception is thrown
     *
     * @param content - String in JSON format representing a map of a list of EdifactSchedules
     * @param interchangeId - Interchange ID of inbound file
     * @return - List of mapped Canonical Schedules
     */
    @Override
    public List<CanonicalSchedule> mapStringToCanonical(String content, String interchangeId) throws IOException {
        List<EdifactSchedule> inboundSchedules = stringToInboundSchedules(content, EdifactSchedule.class);

        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : inboundSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            canonicalSchedule.setInterchangeId(interchangeId);
            mapInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp(), canonicalSchedule);
            mapActionType(edifactSchedule.getActionType(), canonicalSchedule, edifactActionTypeMap);
            mapConveyanceReferenceNumber(edifactSchedule.getConveyanceReferenceNumber(), canonicalSchedule);
            mapCarrier(edifactSchedule.getScacCode(), canonicalSchedule);
            canonicalSchedule.setAllowsRORO(edifactSchedule.getAllowsRORO());
            canonicalSchedule.setAllowsBreakbulk(edifactSchedule.getAllowsBreakbulk());

            if (!CanonicalActionType.CANCELLATION.getAttribute().equalsIgnoreCase(canonicalSchedule.getActionType())) {
                mapEdifactDocumentTimestamp(edifactSchedule.getDocumentDate(), canonicalSchedule);
                mapVesselOwner(edifactSchedule.getVesselOwner(), canonicalSchedule);
                mapLloydsNumber(edifactSchedule.getLloydsNumber(), canonicalSchedule);
                mapVesselName(edifactSchedule.getVesselName(), canonicalSchedule);
                mapEdifactVoyageNumbers(edifactSchedule.getVoyageNumbers(), canonicalSchedule);
                mapEdifactServiceName(edifactSchedule.getServiceName(), canonicalSchedule);
                mapEdifactPorts(edifactSchedule.getPorts(), canonicalSchedule);
                checkCanonicalPorts(canonicalSchedule);
            }

            additionalValidations(edifactSchedule, canonicalSchedule);
            canonicalSchedules.add(canonicalSchedule);
        }
        return canonicalSchedules;
    }

    private void mapEdifactDocumentTimestamp(EdifactDate edifactDate, CanonicalSchedule canonicalSchedule) {
        if (edifactDate == null) {
            log.warn(DOCUMENT_DATETIME_MISSING);
        } else {
            mapDocumentTimestamp(edifactDate.getDateValue(), canonicalSchedule);
        }
    }

    private void mapEdifactVoyageNumbers(List<EdifactVoyage> edifactVoyages, CanonicalSchedule canonicalSchedule) {
        int voyageCnt = 0;
        int altVoyageCnt = 0;
        if (edifactVoyages != null) {
            for (EdifactVoyage edifactVoyage : edifactVoyages) {
                if (edifactVoyage != null) {
                    String voyageType = edifactVoyage.getVoyageType();
                    if (EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageType)) {
                        voyageCnt++;
                        mapVoyageNumber(edifactVoyage.getVoyageValue(), canonicalSchedule);
                    } else if (EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(voyageType)) {
                        altVoyageCnt++;
                        mapAlternateVoyageNumber(edifactVoyage.getVoyageValue(), canonicalSchedule);
                    } else {
                        log.warn(String.format(INVALID_VOYAGE_REFERENCE_TYPE, voyageType));
                    }
                }
            }
        }
        if (voyageCnt > 1) {
            canonicalSchedule.addError(MULTIPLE_VOYAGE_NUMBER_PROVIDED);
        } else if (voyageCnt == 0) {
            canonicalSchedule.addError(VVOYAGE_NUMBER_MISSING);
        }
        if (altVoyageCnt > 1) {
            canonicalSchedule.addError(MULTIPLE_ALTERNATE_VOYAGE_NUMBER_PROVIDED);
        }
    }

    private void mapEdifactServiceName(List<String> serviceNames, CanonicalSchedule canonicalSchedule) {
        int serviceNameCount = 0;
        if (serviceNames != null) {
            for (String serviceName : serviceNames) {
                serviceNameCount++;
                mapServiceName(serviceName, canonicalSchedule);
            }
        }
        if (serviceNameCount > 1) {
            log.warn(MULTIPLE_SERVICE_NAMES_PROVIDED);
        }
    }

    private void mapEdifactPorts(List<EdifactPort> edifactPorts, CanonicalSchedule canonicalSchedule) {
        if (edifactPorts == null) {
            canonicalSchedule.addError(PORTS_MISSING);
            return;
        }
        List<CanonicalPort> canonicalPorts = new ArrayList<>();
        for(EdifactPort edifactPort: edifactPorts) {
            if (edifactPort == null) {
                canonicalSchedule.addError(PORT_MISSING);
                continue;
            } else if (edifactPort.getLocResponsibleAgencyCode() == null ||
                    !EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactPort.getLocResponsibleAgencyCode())) {
                canonicalSchedule.addError(INVALID_LOC_RESPONSIBLE_AGENCY_CODE);
                continue;
            }
            CanonicalPort port = new CanonicalPort();
            mapPortType(edifactPort.getPortType(), port, edifactPortTypeMap);
            mapPortUnCode(edifactPort.getUnLocCode(), port);
            mapEdifactPortDates(edifactPort.getDates(), port);
            canonicalPorts.add(port);
        }
        canonicalSchedule.setPorts(canonicalPorts);
    }

    private void  mapEdifactPortDates(List<EdifactDate> edifactPortDates, CanonicalPort canonicalPort) {
        if (edifactPortDates == null) {
            canonicalPort.addError(String.format(PORT_DATES_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            return;
        }
        for(EdifactDate edifactPortDate: edifactPortDates) {
            if (edifactPortDate == null) {
                canonicalPort.addError(String.format(PORT_DATE_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
                continue;
            }
            if ( emptyDate(edifactPortDate.getDateValue(), canonicalPort) ||
                    invalidDateFormat(edifactPortDate, canonicalPort) ||
                    mismatchedDateFormatToDateValue(edifactPortDate, canonicalPort)) {
                continue;
            }
            mapPortDate(canonicalPort, edifactPortDate.getDateType(), edifactPortDate.getDateValue(), edifactDateTypeMap);
        }
    }

    private void additionalValidations(EdifactSchedule edifactSchedule, CanonicalSchedule canonicalSchedule) {
        if ((edifactSchedule.getNadCodeQualifier() == null) ||
                (!EdifactQualifier.NAD_CODE_QUALIFIER.getAttribute().equalsIgnoreCase(edifactSchedule.getNadCodeQualifier()))) {
            canonicalSchedule.addError(INVALID_NAD_CODE_QUALIFIER);
        }
        if ((Strings.isNullOrEmpty(edifactSchedule.getLloydsResponsibleAgencyCode()) ||
                !EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getLloydsResponsibleAgencyCode()))) {
            canonicalSchedule.addError(INVALID_LLOYDS_RESPONSIBLE_AGENCY_CODE);
        }
        if ((edifactSchedule.getNadResponsibleAgencyCode() == null) ||
                (!EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getNadResponsibleAgencyCode()))) {
            log.warn(INVALID_NAD_RESPONSIBLE_AGENCY_CODE);
        }
    }


    private boolean invalidDateFormat(EdifactDate edifactPortDate, CanonicalPort canonicalPort) {
        if (!EdifactDateFormat.CCYYMMDD.getAttribute().equalsIgnoreCase(edifactPortDate.getDateFormatId()) &&
                !EdifactDateFormat.CCYYMMDDHHMM.getAttribute().equalsIgnoreCase(edifactPortDate.getDateFormatId())) {
            canonicalPort.addError(String.format(INVALID_PORT_DATE_FORMAT_TYPE, edifactPortDate.getDateFormatId(), canonicalPort.getUnLocCode()));
            return true;
        }
        return false;
    }

    private boolean mismatchedDateFormatToDateValue(EdifactDate edifactPortDate, CanonicalPort canonicalPort) {
        String dateFormat = edifactPortDate.getDateFormatId();
        String dateValue = edifactPortDate.getDateValue();
        boolean result = false;
        if (EdifactDateFormat.CCYYMMDD.getAttribute().equalsIgnoreCase(dateFormat) &&
                dateValue != null &&
                dateValue.length() < 8) {
            canonicalPort.addError(String.format(INVALID_PORT_DATE_FORMAT, edifactPortDate.getDateValue(), EdifactDateFormat.CCYYMMDD.getFormat(), canonicalPort.getUnLocCode()));
            result = true;
        } else if (EdifactDateFormat.CCYYMMDDHHMM.getAttribute().equalsIgnoreCase(dateFormat) &&
                        dateValue != null &&
                        dateValue.length() < 12) {
            canonicalPort.addError(String.format(INVALID_PORT_DATE_FORMAT, edifactPortDate.getDateValue(), EdifactDateFormat.CCYYMMDDHHMM.getFormat(), canonicalPort.getUnLocCode()));
            result = true;
        }
        return result;
    }
}
