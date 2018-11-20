package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactVoyage;
import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.SaveDeletedScheduleUtil;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactQualifier;
import com.inttra.mercury.oceanschedules.process.inbound.util.edifact.EdifactVoyageType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Slf4j
@Singleton
public class EdifactMapper implements InboundToCanonicalScheduleMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
    private final static String NO_CONTENT = "Content from Edifact to JSON Mapped file has no content";
    private final static String NO_SCHEDULES = "No schedules were found in Edifact to JSON Mapped file";
    private final static String NO_PORTS = "No ports found";
    private final static String INVALID_NAD_CODE_QUALIFIER = "Invalid NAD code qualifier, skipping schedule";
    private final static String INVALID_NAD_RESPONSIBLE_AGENCY_CODE = "Invalid NAD responsible agency code";
    private final static String INVALID_LOC_RESPONSIBLE_AGENCY_CODE = "Invalid LOC responsible agency code, skipping port";
    private final static String INVALID_LLOYDS_RESPONSIBLE_AGENCY_CODE = "Invalid Lloyds responsible agency code, skipping schedule";
    private final static String MULTIPLE_VOYAGE_NUMBER_PROVIDED = "Multiple Voyage Numbers provided, skipping schedule";
    private final static String MULTIPLE_ALTERNATE_VOYAGE_NUMBER_PROVIDED = "Multiple Alternate Voyage Numbers provided, skipping schedule";

    private final EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;
    private final InformationLogger informationLogger;
    private final SaveDeletedScheduleUtil saveDeletedScheduleUtil;

    @Inject
    public EdifactMapper(EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver,
                         InformationLogger informationLogger,
                         SaveDeletedScheduleUtil saveDeletedScheduleUtil) {
        this.edifactCanonicalScheduleResolver = edifactCanonicalScheduleResolver;
        this.informationLogger = informationLogger;
        this.saveDeletedScheduleUtil = saveDeletedScheduleUtil;
    }

    @Override
    public List<CanonicalSchedule> getCanonicalSchedules(String content) throws IOException {
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(content, EdifactScheduleWrapper.class);
        if (edifactScheduleWrapper == null) {
            informationLogger.addWarnLog(NO_CONTENT);
            return new ArrayList<>();
        }
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedules();
        if (edifactSchedules == null) {
            informationLogger.addWarnLog(NO_SCHEDULES);
            return new ArrayList<>();
        }
        List<EdifactSchedule> schedulesMarkedForDelete = new ArrayList<>();
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : edifactSchedules) {
            informationLogger.addInfoLog(String.format("Processing Conveyance Reference Number %s", edifactSchedule.getConveyanceReferenceNumber()));
            if (invalidScheduleOrDeleted(edifactSchedule, schedulesMarkedForDelete)) {
                continue;
            }
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            setCanonicalScheduleValues(edifactSchedule, canonicalSchedule);
            edifactCanonicalScheduleResolver.resolveEdifactCanonicalSchedule().accept(edifactSchedule, canonicalSchedule);
            canonicalSchedules.add(canonicalSchedule);
        }
        if (schedulesMarkedForDelete.size() > 0) {
            saveDeletedScheduleUtil.saveDeleteEdifactSchedule(schedulesMarkedForDelete);
        }
        return canonicalSchedules;
    }

    private void setCanonicalScheduleValues(EdifactSchedule edifactSchedule, CanonicalSchedule canonicalSchedule) {
        canonicalSchedule.setInterchangeTimestamp(setInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp()));
        canonicalSchedule.setScacCode(edifactSchedule.getScacCode());
        canonicalSchedule.setConveyanceReferenceNumber(edifactSchedule.getConveyanceReferenceNumber());
        canonicalSchedule.setVesselOwner(edifactSchedule.getVesselOwner());
        canonicalSchedule.setLloydsNumber(edifactSchedule.getLloydsNumber());
        canonicalSchedule.setVesselName(edifactSchedule.getVesselName());
        if (edifactSchedule.getPorts() != null) {
            List<CanonicalPort> ports = new ArrayList<>();
            Iterator<EdifactPort> portIterator = edifactSchedule.getPorts().iterator();
            while (portIterator.hasNext()) {
                EdifactPort edifactPort = portIterator.next();
                if (edifactPort.getLocResponsibleAgencyCode() != null &&
                        !EdifactQualifier.LOC_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactPort.getLocResponsibleAgencyCode())) {
                    informationLogger.addErrorLog(INVALID_LOC_RESPONSIBLE_AGENCY_CODE);
                    portIterator.remove();
                    continue;
                }
                CanonicalPort port = new CanonicalPort();
                port.setUnLocCode(edifactPort.getUnLocCode());
                port.setName(edifactPort.getName());
                ports.add(port);
            }
            canonicalSchedule.setPorts(ports);
        } else {
            informationLogger.addWarnLog(NO_PORTS);
        }
    }

    //TODO: Move to common utility function
    private LocalDateTime setInterchangeTimestamp(String input) {
        LocalDateTime interchangeTimestamp;
        try {
            if (!Strings.isNullOrEmpty(input)) {
                interchangeTimestamp = LocalDateTime.parse(input, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
            } else {
                interchangeTimestamp = null;
            }
        } catch (DateTimeParseException dateTimeParseException) {
            informationLogger.addWarnLog(String.format("Could not transform date/time value %s using format %s", input, DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
            interchangeTimestamp = null;
        }
        return interchangeTimestamp;
    }

    private boolean checkVoyageCount(List<EdifactVoyage> edifactVoyageList) {
        return edifactVoyageList.stream().filter(Objects::nonNull)
                .filter(edifactVoyage -> EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(edifactVoyage.getVoyageType()))
                .count() > 1;
    }

    private boolean checkAlternateVoyageCount(List<EdifactVoyage> edifactVoyageList) {
        return edifactVoyageList.stream().filter(Objects::nonNull)
                .filter(edifactVoyage -> EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute().equalsIgnoreCase(edifactVoyage.getVoyageType()))
                .count() > 1;
    }

    private boolean invalidScheduleOrDeleted(EdifactSchedule edifactSchedule, List<EdifactSchedule> schedulesMarkedForDelete) {
        if ((edifactSchedule.getActionType() == null) ||
                (EdifactActionType.CANCELLATION.getAttribute().equalsIgnoreCase(edifactSchedule.getActionType()))) {
            schedulesMarkedForDelete.add(edifactSchedule);
            return true;
        }
        if ((edifactSchedule.getVoyageNumbers() == null) ||
                (checkVoyageCount(edifactSchedule.getVoyageNumbers()))) {
            informationLogger.addErrorLog(MULTIPLE_VOYAGE_NUMBER_PROVIDED);
            return true;
        }
        if ((edifactSchedule.getVoyageNumbers() == null) ||
                (checkAlternateVoyageCount(edifactSchedule.getVoyageNumbers()))) {
            informationLogger.addErrorLog(MULTIPLE_ALTERNATE_VOYAGE_NUMBER_PROVIDED);
            return true;
        }
        if ((edifactSchedule.getNadCodeQualifier() == null) ||
                (!EdifactQualifier.NAD_CODE_QUALIFIER.getAttribute().equalsIgnoreCase(edifactSchedule.getNadCodeQualifier()))) {
            informationLogger.addErrorLog(INVALID_NAD_CODE_QUALIFIER);
            return true;
        }
        if ((edifactSchedule.getLloydsResponsibleAgencyCode() == null) ||
                (!EdifactQualifier.LLOYDS_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getLloydsResponsibleAgencyCode()))) {
            informationLogger.addErrorLog(INVALID_LLOYDS_RESPONSIBLE_AGENCY_CODE);
            return true;
        }
        if ((edifactSchedule.getNadResponsibleAgencyCode() == null) ||
                (!EdifactQualifier.NAD_RESPONSIBLE_AGENCY_CODE.getAttribute().equalsIgnoreCase(edifactSchedule.getNadResponsibleAgencyCode()))) {
            informationLogger.addWarnLog(INVALID_NAD_RESPONSIBLE_AGENCY_CODE);
        }
        return false;
    }
}
