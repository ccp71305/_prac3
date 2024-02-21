package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalDateType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public abstract class InboundToCanonicalMapper {

    private static final String SCHEDULE_KEY = "schedules";
    private static final String NO_CONTENT = "Content is null or empty";
    private static final String KEY_NOT_FOUND = "Content is missing '"+ SCHEDULE_KEY + "' field";
    private static final String SCHEDULES_NOT_FOUND = "Content does not have a list of inbound schedules";

    private static final String CARRIER_ID = "carrierId";

    private static final String INTERCHANGE_DATETIME_MISSING = "Interchange date/time value was not found";
    private static final String INTERCHANGE_DATETIME_FORMAT = DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute();
    private static final String INTERCHANGE_DATETIME_INVALID_FORMAT = "Could not transform interchange date/time value %s using format %s";

    private static final String DATETIME_FORMAT = DateResolver.DATE_TIME_PATTERN.getAttribute();
    private static final int UPPER_DATETIME_LENGTH_LIMIT = Integer.parseInt(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
    private static final int LOWER_DATETIME_LENGTH_LIMIT = Integer.parseInt(DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());

    protected static final String INVALID_ACTION_TYPE = "Invalid action type was provided: %s";
    protected static final String MISSING_ACTION_TYPE = "Action type was not provided";

    protected static final String DOCUMENT_DATETIME_MISSING = "Document Date/time value was not found";
    private static final String DOCUMENT_DATETIME_INVALID_LENGTH = "Document Date/time %s has invalid length %d";
    private static final String DOCUMENT_DATETIME_INVALID_FORMAT = "Could not transform document date/time value %s using format %s";

    private static final String SCAC_CODE_MISSING = "SCAC Code was not found";
    private static final String SCAC_CODE_INVALID = "SCAC Code %s is invalid";
    private static final String CARRIER_ID_MISSING = "Carrier Id missing";

    private static final String CONVEYANCE_REF_NUM_MISSING = "Conveyance Reference Number was not found";
    private static final String VESSEL_OWNER_MISSING = "Vessel Owner was not found";
    private static final String LLOYDS_NUMBER_MISSING = "Lloyds Number was not found";
    private static final String VESSEL_NAME_MISSING = "Vessel Name was not found";
    protected static final String VVOYAGE_NUMBER_MISSING = "Voyage Number was not found";
    protected static final String MULTIPLE_VOYAGE_NUMBER_PROVIDED = "Multiple Voyage Numbers provided";
    protected static final String MULTIPLE_ALTERNATE_VOYAGE_NUMBER_PROVIDED = "Multiple Alternate Voyage Numbers provided";
    protected static final String MULTIPLE_SERVICE_NAMES_PROVIDED = "Multiple Service Names provided";

    protected static final String PORTS_MISSING = "No ports were provided";
    protected static final String PORT_MISSING = "Inbound Port was not provided";
    protected static final String INVALID_LOC_RESPONSIBLE_AGENCY_CODE = "Invalid LOC responsible agency code, skipping port";
    protected static final String INVALID_PORT_TYPE = "Invalid port type was received: %s";
    protected static final String UNCODE_MISSING = "UN Location code was not provided for port type '%s'";
    protected static final String UNCODE_CODE_INVALID = "UN LocationCode %s is invalid for port type '%s'";
    protected static final String PORT_DATES_MISSING = "No dates were provided for this port %s-%s";
    protected static final String PORT_DATE_MISSING = "No date was provided for this port %s-%s";
    protected static final String INVALID_PORT_DATE_FORMAT_TYPE = "Invalid date format type %s was received for port %s";
    protected static final String INVALID_PORT_DATE_FORMAT = "Invalid date value %s was provided for format %s, port %s";
    protected static final String LOCATION_DATETIME_MISSING = "Location date/time value was not provided for %s-%s";
    protected static final String LOCATION_DATETIME_INVALID_LENGTH = "Location date/time %s has invalid length %d, for %s-%s";
    protected static final String LOCATION_DATETIME_INVALID_FORMAT = "Could not transform location date/time value %s using format %s, for %s-%s";
    protected static final String INVALID_PORT_DATE_TYPE = "Invalid date type %s was received for port %s-%s";
    protected static final String DATE_OUTOF_BOUNDS = "The %s %s is beyond the threshold date %s";

    protected static final String ORIGIN_PORT_MISSING = "Origin Port missing";
    protected static final String DESTINATION_PORT_MISSING = "Destination Port missing";
    protected static final String ORIGIN_PORT_MISSING_DEPARTURE_DATE = "Origin Port %s does not have a departure date";
    protected static final String DESTINATION_PORT_MISSING_ARRIVAL_DATE = "Destination Port %s does not have an arrival date";

    private static final String DEFAULT_VESSEL_OWNER = "";
    private static final String DEFAULT_LLOYDS_NUMBER = "9999999";
    private static final String DEFAULT_VESSEL_NAME = "TO BE DECIDED";
    private static final int SERVICE_NAME_LENGTH = 60;
    private final static int LLOYDS_CHARACTER_LIMIT = 7;
    private final static int LLOYDS_CHARACTER_LIMIT_INDEX = LLOYDS_CHARACTER_LIMIT-1;


    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final GeographyService geographyService;


    @Inject
    public InboundToCanonicalMapper(NetworkParticipantServiceImpl networkParticipantServiceImpl,
                                    GeographyService geographyService) {
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.geographyService = geographyService;
    }

    public abstract List<CanonicalSchedule> mapStringToCanonical(String content, String interchangeId) throws IOException;

    protected <S> List<S> stringToInboundSchedules(String content, Class scheduleClass) throws IOException {
        if (Strings.isNullOrEmpty(content)) {
            throw new IllegalArgumentException(NO_CONTENT);
        }
        ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
        TypeFactory typeFactory = mapper.getTypeFactory();
        JavaType listType = typeFactory.constructCollectionType(List.class, scheduleClass);
        JavaType stringType = typeFactory.constructType(String.class);
        JavaType mapType = typeFactory.constructMapType(Map.class, stringType, listType);

        Map<String, List<S>> inboundSchedules = mapper.readValue(content, mapType);
        if (!inboundSchedules.containsKey(SCHEDULE_KEY)) {
            throw new IllegalArgumentException(KEY_NOT_FOUND);
        }
        List<S> schedules = inboundSchedules.get(SCHEDULE_KEY);
        if (schedules == null || schedules.isEmpty()) {
            throw new IllegalArgumentException(SCHEDULES_NOT_FOUND);
        }
        log.info("Found {} inbound schedules", schedules.size());
        return schedules;
    }

    protected void mapInterchangeTimestamp(String inboundInterchangeDatetime, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(inboundInterchangeDatetime)) {
            canonicalSchedule.addError(INTERCHANGE_DATETIME_MISSING);
            return;
        }
        try {
            canonicalSchedule.setInterchangeTimestamp(LocalDateTime.parse(inboundInterchangeDatetime, DateTimeFormatter.ofPattern(INTERCHANGE_DATETIME_FORMAT)));
        } catch (DateTimeParseException e) {
            canonicalSchedule.addError(String.format(INTERCHANGE_DATETIME_INVALID_FORMAT, inboundInterchangeDatetime, INTERCHANGE_DATETIME_FORMAT));
        }
    }

    protected void mapActionType(String inboundActionType, CanonicalSchedule canonicalSchedule, Map<String, String> actionTypes) {
        if (actionTypes.containsKey(inboundActionType)) {
            canonicalSchedule.setActionType(actionTypes.get(inboundActionType));
         } else {
            if (Strings.isNullOrEmpty(inboundActionType)) {
                canonicalSchedule.addError(MISSING_ACTION_TYPE);
            } else {
                canonicalSchedule.addError(String.format(INVALID_ACTION_TYPE, inboundActionType));
            }
        }
    }

    protected void mapDocumentTimestamp(String inboundDocumentDatetime, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(inboundDocumentDatetime)) {
            log.warn(DOCUMENT_DATETIME_MISSING);
            return;
        }
        int dateLength = inboundDocumentDatetime.length();
        String fixedDatetimeString;
        if ( dateLength >= UPPER_DATETIME_LENGTH_LIMIT) {
            fixedDatetimeString = inboundDocumentDatetime.substring(0, UPPER_DATETIME_LENGTH_LIMIT);
        } else if (dateLength == LOWER_DATETIME_LENGTH_LIMIT) {
            fixedDatetimeString = inboundDocumentDatetime.concat(DateResolver.APPEND_TIME.getAttribute());
        } else {
            log.warn(String.format(DOCUMENT_DATETIME_INVALID_LENGTH, inboundDocumentDatetime, dateLength));
            return;
        }
        try {
            canonicalSchedule.setDocumentTimestamp(LocalDateTime.parse(fixedDatetimeString, DateTimeFormatter.ofPattern(DATETIME_FORMAT)));
        } catch (DateTimeParseException e) {
            log.warn(String.format(DOCUMENT_DATETIME_INVALID_FORMAT, inboundDocumentDatetime, DATETIME_FORMAT));
        }
    }

    protected void mapCarrier(String scacCode, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(scacCode)) {
            canonicalSchedule.addError(SCAC_CODE_MISSING);
            return;
        }
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceImpl.getByScacCode(scacCode);
        if (!networkParticipantOptional.isPresent()) {
            canonicalSchedule.addError(String.format(SCAC_CODE_INVALID, scacCode));
            return;
        }
        NetworkParticipant networkParticipant = networkParticipantOptional.get();
        canonicalSchedule.setScacCode(scacCode);
        canonicalSchedule.setNetworkParticipantId(networkParticipant.getId());
        canonicalSchedule.setCompanyName(networkParticipant.getName());
        networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
            if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                canonicalSchedule.setCarrierId(Integer.parseInt(identifier.getValue()));
            }
        });
        if (canonicalSchedule.getCarrierId() == null) {
            canonicalSchedule.addError(CARRIER_ID_MISSING);
        }
    }

    protected void mapConveyanceReferenceNumber(String conveyanceReferenceNumber, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(conveyanceReferenceNumber)) {
            canonicalSchedule.addError(CONVEYANCE_REF_NUM_MISSING);
        } else {
            canonicalSchedule.setConveyanceReferenceNumber(conveyanceReferenceNumber);
        }
    }

    protected void mapVesselOwner(String vesselOwner, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(vesselOwner)) {
            log.warn(VESSEL_OWNER_MISSING);
            canonicalSchedule.setVesselOwner(DEFAULT_VESSEL_OWNER);
        } else {
            canonicalSchedule.setVesselOwner(vesselOwner);
        }
    }

    protected void mapLloydsNumber(String lloydsNumber, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(lloydsNumber)) {
            log.warn(LLOYDS_NUMBER_MISSING);
            canonicalSchedule.setLloydsNumber(DEFAULT_LLOYDS_NUMBER);
        } else {
            canonicalSchedule.setLloydsNumber(lloydsNumber);
        }
        canonicalSchedule.setValidLloydsNumber(checkLloydsCodeValid(lloydsNumber));
    }

    protected void mapVesselName(String vesselName, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(vesselName)) {
            log.warn(VESSEL_NAME_MISSING);
            canonicalSchedule.setVesselName(DEFAULT_VESSEL_NAME);
        } else {
            canonicalSchedule.setVesselName(vesselName);
        }
    }

    protected void mapVoyageNumber(String voyageNumber, CanonicalSchedule canonicalSchedule) {
        if (Strings.isNullOrEmpty(voyageNumber)) {
            canonicalSchedule.addError(VVOYAGE_NUMBER_MISSING);
        } else {
            canonicalSchedule.setVoyageNumber(voyageNumber);
        }
    }

    protected void mapAlternateVoyageNumber(String alternateVoyageNumber, CanonicalSchedule canonicalSchedule) {
            canonicalSchedule.setAlternateVoyageNumber(alternateVoyageNumber);
    }

    protected void mapServiceName(String serviceName, CanonicalSchedule canonicalSchedule) {
        if (!Strings.isNullOrEmpty(serviceName) && serviceName.length() > SERVICE_NAME_LENGTH) {
            canonicalSchedule.setServiceName(serviceName.substring(0,SERVICE_NAME_LENGTH));
        } else {
            canonicalSchedule.setServiceName(serviceName);
        }
    }

    protected void mapPortUnCode(String unCode, CanonicalPort canonicalPort) {
        if (Strings.isNullOrEmpty(unCode)) {
            canonicalPort.addError(String.format(UNCODE_MISSING, canonicalPort.getPortType()));
            return;
        }
        Optional<Geography> geographyOptional = geographyService.getByLocationCode(unCode);
        if (!geographyOptional.isPresent()) {
            canonicalPort.addError(String.format(UNCODE_CODE_INVALID, unCode, canonicalPort.getPortType()));
            return;
        }
        Geography geography = geographyOptional.get();
        canonicalPort.setUnLocCode(unCode);
        canonicalPort.setLocationId(geography.getLocationId());
        canonicalPort.setName(geography.getLocationName());
    }

    protected void mapPortType(String inboundPortType, CanonicalPort canonicalPort, Map<String, String> canonicalPortTypes) {
        if (canonicalPortTypes.containsKey(inboundPortType)) {
            canonicalPort.setPortType(canonicalPortTypes.get(inboundPortType));
        } else {
            canonicalPort.addError(String.format(INVALID_PORT_TYPE, inboundPortType));
        }
    }

    protected void mapPortDate(CanonicalPort canonicalPort, String inboundDateType, String inboundDateValue, Map<String, String> canonicalDateTypes) {
        LocalDateTime dateValue = stringToLocationTimestamp(inboundDateValue, canonicalPort);
        if (dateWithinRange(inboundDateType,canonicalDateTypes, dateValue, canonicalPort)) {
            if (CanonicalDateType.ESTIMATED_ARRIVAL_DATE.name().equalsIgnoreCase(canonicalDateTypes.getOrDefault(inboundDateType, null))) {
                if (canonicalPort.getActualArrivalIndicator() == null || !canonicalPort.getActualArrivalIndicator()) {
                    canonicalPort.setArrivalDate(dateValue);
                    canonicalPort.setActualArrivalIndicator(false);
                }
            } else if (CanonicalDateType.ACTUAL_ARRIVAL_DATE.name().equalsIgnoreCase(canonicalDateTypes.getOrDefault(inboundDateType, null))) {
                canonicalPort.setArrivalDate(dateValue);
                canonicalPort.setActualArrivalIndicator(true);
            } else if (CanonicalDateType.ESTIMATED_DEPARTURE_DATE.name().equalsIgnoreCase(canonicalDateTypes.getOrDefault(inboundDateType, null))) {
                if (canonicalPort.getActualDepartureIndicator() == null || !canonicalPort.getActualDepartureIndicator()) {
                    canonicalPort.setDepartureDate(dateValue);
                    canonicalPort.setActualDepartureIndicator(false);
                }
            } else if (CanonicalDateType.ACTUAL_DEPARTURE_DATE.name().equalsIgnoreCase(canonicalDateTypes.getOrDefault(inboundDateType, null))) {
                canonicalPort.setDepartureDate(dateValue);
                canonicalPort.setActualDepartureIndicator(true);
            } else {
                log.warn(String.format(INVALID_PORT_DATE_TYPE, inboundDateType, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            }
        }
    }

    private boolean dateWithinRange(String inboundDateType,Map<String, String> canonicalDateTypes, LocalDateTime dateValue, CanonicalPort canonicalPort) {
        LocalDateTime thresholdDate = LocalDateTime.now().plusYears(3);
        if (dateValue == null || dateValue.isBefore(thresholdDate)) {
            return true;
        } else {
            canonicalPort.addError(String.format(DATE_OUTOF_BOUNDS, canonicalDateTypes.getOrDefault(inboundDateType, null), dateValue.toLocalDate(), thresholdDate.toLocalDate()));
            return false;
        }
    }

    protected LocalDateTime stringToLocationTimestamp(String locationDatetime, CanonicalPort canonicalPort) {
        if (Strings.isNullOrEmpty(locationDatetime)) {
            canonicalPort.addError(String.format(LOCATION_DATETIME_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            return null;
        }
        int dateLength = locationDatetime.length();
        String fixedDatetimeString;
        if ( dateLength >= UPPER_DATETIME_LENGTH_LIMIT) {
            fixedDatetimeString = locationDatetime.substring(0, UPPER_DATETIME_LENGTH_LIMIT);
        } else if (dateLength == LOWER_DATETIME_LENGTH_LIMIT) {
            fixedDatetimeString = locationDatetime.concat(DateResolver.APPEND_TIME.getAttribute());
        } else {
            canonicalPort.addError(String.format(LOCATION_DATETIME_INVALID_LENGTH, locationDatetime, dateLength, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            return null;
        }
        try {
            return LocalDateTime.parse(fixedDatetimeString, DateTimeFormatter.ofPattern(DATETIME_FORMAT));
        } catch (DateTimeParseException e) {
            canonicalPort.addError(String.format(LOCATION_DATETIME_INVALID_FORMAT, locationDatetime, DATETIME_FORMAT, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
        }
        return null;
    }

    protected void checkCanonicalPorts(CanonicalSchedule canonicalSchedule) {
        boolean missingOriginPort = true;
        boolean missingDestinationPort = true;
        List<CanonicalPort> canonicalPorts = canonicalSchedule.getPorts();
        if (canonicalPorts != null) {
            for (CanonicalPort canonicalPort : canonicalSchedule.getPorts()) {
                if (isOriginPort(canonicalPort)) {
                    missingOriginPort = false;
                    if (missingDepartureDate(canonicalPort)) {
                        canonicalPort.addError(String.format(ORIGIN_PORT_MISSING_DEPARTURE_DATE, canonicalPort.getUnLocCode()));
                    }
                } else if (isDestinationPort(canonicalPort)) {
                    missingDestinationPort = false;
                    if (missingArrivalDate(canonicalPort)) {
                        canonicalPort.addError(String.format(DESTINATION_PORT_MISSING_ARRIVAL_DATE, canonicalPort.getUnLocCode()));
                    }
                }
            }
        }
        if (missingOriginPort) {
            canonicalSchedule.addError(ORIGIN_PORT_MISSING);
        }
        if (missingDestinationPort) {
            canonicalSchedule.addError(DESTINATION_PORT_MISSING);
        }
    }

    protected boolean isOriginPort(CanonicalPort canonicalPort) {
        return CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(canonicalPort.getPortType()) ||
                CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(canonicalPort.getPortType());
    }

    protected boolean isDestinationPort(CanonicalPort canonicalPort) {
        return CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(canonicalPort.getPortType()) ||
                CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(canonicalPort.getPortType());
    }

    protected boolean missingDepartureDate(CanonicalPort canonicalPort) {
        return canonicalPort.getDepartureDate() == null;
    }

    protected boolean missingArrivalDate(CanonicalPort canonicalPort) {
        return canonicalPort.getArrivalDate() == null;
    }

    protected boolean emptyDate(String dateValue, CanonicalPort canonicalPort) {
        if (Strings.isNullOrEmpty(dateValue)) {
            canonicalPort.addError(String.format(LOCATION_DATETIME_MISSING, canonicalPort.getUnLocCode(), canonicalPort.getPortType()));
            return true;
        }
        return false;
    }

    private static Boolean checkLloydsCodeValid(String lloydsCode) {
        if (lloydsCode != null &&
                lloydsCode.length() == LLOYDS_CHARACTER_LIMIT &&
                !DEFAULT_LLOYDS_NUMBER.equals(lloydsCode)) {
            int sum = 0;
            for (int j = 0; j < LLOYDS_CHARACTER_LIMIT_INDEX; j++) {
                char c = lloydsCode.charAt(j);
                if ('0' <= c && c <= '9') {
                    sum += (c - 48) * (LLOYDS_CHARACTER_LIMIT-j);
                } else {
                    sum = 0;
                    break;
                }
            }
            return ((sum != 0) && ((sum % 10) == (lloydsCode.charAt(LLOYDS_CHARACTER_LIMIT_INDEX) - 48)));
        }
        return false;
    }
}
