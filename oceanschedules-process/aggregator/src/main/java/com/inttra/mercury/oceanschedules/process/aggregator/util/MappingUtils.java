package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import com.inttra.mercury.oceanschedules.process.common.model.ScheduleSourceType;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class MappingUtils {

    private static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN);
    private final static int LLOYDS_CHARACTER_LIMIT = 7;
    private final static int LLOYDS_CHARACTER_LIMIT_INDEX = LLOYDS_CHARACTER_LIMIT - 1;
    private final static String INVALID_LLOYDS_CODE = "9999999";

    public static InttraSchedule mapSparktoInttraSchedule(SparkPortPairSchedule sparkPortPairSchedule) {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setScac(sparkPortPairSchedule.getScacCode());
        inttraSchedule.setActionType(sparkPortPairSchedule.getActionType() != null ? ActionType.fromAttribute(sparkPortPairSchedule.getActionType()) : ActionType.REISSUE);
        inttraSchedule.setAllowsRORO(sparkPortPairSchedule.getAllowsRORO());
        inttraSchedule.setAllowsBreakbulk(sparkPortPairSchedule.getAllowsBreakbulk());
        inttraSchedule.setNetworkParticipantId(sparkPortPairSchedule.getNetworkParticipantId());
        inttraSchedule.setCarrierId(sparkPortPairSchedule.getCarrierId());
        inttraSchedule.setCarrierName(sparkPortPairSchedule.getCompanyName());
        inttraSchedule.setImoNumber(sparkPortPairSchedule.getLloydsNumber());
        inttraSchedule.setVesselName(sparkPortPairSchedule.getVesselName());
        inttraSchedule.setVoyageNumber(sparkPortPairSchedule.getVoyageNumber());
        inttraSchedule.setServiceName(sparkPortPairSchedule.getServiceName());
        inttraSchedule.setOriginPortType(sparkPortPairSchedule.getLoadPortType() != null ? PortType.fromAttribute(sparkPortPairSchedule.getLoadPortType()) : null);
        inttraSchedule.setOriginUnloc(sparkPortPairSchedule.getLoadPortUnLocCode());
        inttraSchedule.setOriginLocationId(sparkPortPairSchedule.getLoadPortLocationId());
        inttraSchedule.setOriginCityName(sparkPortPairSchedule.getLoadPortName());
        inttraSchedule.setOriginDepartureDate(StringUtils.isNotBlank(sparkPortPairSchedule.getLoadPortDepartureDate()) ? LocalDateTime.parse(sparkPortPairSchedule.getLoadPortDepartureDate(), DATE_TIME_FORMATTER) : null);
        inttraSchedule.setOriginArrivalDateActual(sparkPortPairSchedule.getLoadPortActualArrivalIndicator());
        inttraSchedule.setOriginArrivalDate(StringUtils.isNotBlank(sparkPortPairSchedule.getLoadPortArrivalDate()) ? LocalDateTime.parse(sparkPortPairSchedule.getLoadPortArrivalDate(), DATE_TIME_FORMATTER) : null);
        inttraSchedule.setOriginArrivalDateActual(sparkPortPairSchedule.getLoadPortActualArrivalIndicator());
        inttraSchedule.setDestinationPortType(sparkPortPairSchedule.getDestinationPortType() != null ? PortType.fromAttribute(sparkPortPairSchedule.getDestinationPortType()) : null);
        inttraSchedule.setDestinationUnloc(sparkPortPairSchedule.getDestinationPortUnLocCode());
        inttraSchedule.setDestinationLocationId(sparkPortPairSchedule.getDestinationPortLocationId());
        inttraSchedule.setDestinationCityName(sparkPortPairSchedule.getDestinationPortName());
        inttraSchedule.setDestinationArrivalDate(StringUtils.isNotBlank(sparkPortPairSchedule.getDestinationPortArrivalDate()) ? LocalDateTime.parse(sparkPortPairSchedule.getDestinationPortArrivalDate(), DATE_TIME_FORMATTER) : null);
        inttraSchedule.setDestinationArrivalDateActual(sparkPortPairSchedule.getDestinationPortActualArrivalIndicator());
        inttraSchedule.setDestinationDepartureDate(StringUtils.isNotBlank(sparkPortPairSchedule.getDestinationPortDepartureDate()) ? LocalDateTime.parse(sparkPortPairSchedule.getDestinationPortDepartureDate(), DATE_TIME_FORMATTER) : null);
        inttraSchedule.setDestinationDepartureDateActual(sparkPortPairSchedule.getDestinationPortActualDepartureIndicator());
        inttraSchedule.setShortenedScheduleId(sparkPortPairSchedule.getShortenedScheduleId());
        inttraSchedule.setHashString(sparkPortPairSchedule.getHashString());
        inttraSchedule.setTotalDuration(SharedUtil.durationInDays(inttraSchedule.getOriginDepartureDate(), inttraSchedule.getDestinationArrivalDate()));
        inttraSchedule.setVesselOwner(sparkPortPairSchedule.getVesselOwner());
        inttraSchedule.setAlternateVoyageNumber(sparkPortPairSchedule.getAlternateVoyageNumber());
        inttraSchedule.setScheduleSource(ScheduleSourceType.EDI.getScheduleSource());
        inttraSchedule.setScheduleType(SharedUtil.UNSPECIFIED);
        inttraSchedule.setInterchangeTimestamp(sparkPortPairSchedule.getInterchangeTimestamp());
        inttraSchedule.setConveyanceReferenceNumber(sparkPortPairSchedule.getConveyanceReferenceNumber());
        inttraSchedule.setOriginDepartureDateActual(sparkPortPairSchedule.getLoadPortActualDepartureIndicator());
        inttraSchedule.setCreatedDate(StringUtils.isNotBlank(sparkPortPairSchedule.getCreatedDate())?LocalDateTime.parse(sparkPortPairSchedule.getCreatedDate(),DATE_TIME_FORMATTER):
                StringUtils.isNotBlank(sparkPortPairSchedule.getInterchangeTimestamp()) ? LocalDateTime.parse(sparkPortPairSchedule.getInterchangeTimestamp(), DATE_TIME_FORMATTER) : null);
        return inttraSchedule;
    }

    public static @NotNull SparkPortPairSchedule mapInttraScheduleToSparkSchedule(InttraSchedule inttraSchedule) {
        SparkPortPairSchedule schedule = new SparkPortPairSchedule();
        schedule.setShortenedScheduleId(inttraSchedule.getShortenedScheduleId());
        schedule.setHashString(inttraSchedule.getHashString());
        if (StringUtils.isNotBlank(inttraSchedule.getInterchangeTimestamp())) {
            schedule.setInterchangeTimestamp(inttraSchedule.getInterchangeTimestamp());
        } else if (inttraSchedule.getScheduleSource() != null && inttraSchedule.getScheduleSource().equalsIgnoreCase(ScheduleSourceType.API.getScheduleSource())) {
            schedule.setInterchangeTimestamp(inttraSchedule.getCreatedDate().format(DATE_TIME_FORMATTER));
        } else {
            String endOfDay = LocalDateTime.of(LocalDateTime.now(ZoneId.of("UTC")).toLocalDate(), LocalTime.MAX).format(DATE_TIME_FORMATTER);
            schedule.setInterchangeTimestamp(endOfDay);
        }
        schedule.setDocumentTimestamp(inttraSchedule.getCreatedDate()!=null? inttraSchedule.getCreatedDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setCreatedDate(inttraSchedule.getCreatedDate()!=null? inttraSchedule.getCreatedDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setActionType(inttraSchedule.getActionType() != null ? String.valueOf(inttraSchedule.getActionType().getAttribute()) : ActionType.REISSUE.getAttribute());
        schedule.setScacCode(inttraSchedule.getScac());
        schedule.setNetworkParticipantId(inttraSchedule.getNetworkParticipantId());
        schedule.setCarrierId(inttraSchedule.getCarrierId());
        schedule.setCompanyName(inttraSchedule.getCarrierName());
        if(inttraSchedule.getConveyanceReferenceNumber() != null && StringUtils.isNotBlank(inttraSchedule.getConveyanceReferenceNumber())) {
            schedule.setConveyanceReferenceNumber(inttraSchedule.getConveyanceReferenceNumber());
        } else {
            schedule.setConveyanceReferenceNumber(StringUtils.stripToEmpty(inttraSchedule.getScac()) +
                    StringUtils.stripToEmpty(inttraSchedule.getVesselName()) +
                    StringUtils.stripToEmpty(inttraSchedule.getVoyageNumber()) +
                    StringUtils.stripToEmpty(inttraSchedule.getOriginUnloc()) +
                    StringUtils.stripToEmpty(inttraSchedule.getDestinationUnloc()));
        }
        schedule.setVesselOwner(inttraSchedule.getVesselOwner());
        schedule.setLloydsNumber(inttraSchedule.getImoNumber());
        schedule.setValidLloydsNumber(checkLloydsCodeValid(schedule.getLloydsNumber()));
        schedule.setVesselName(inttraSchedule.getVesselName());
        schedule.setVoyageNumber(inttraSchedule.getVoyageNumber());
        schedule.setAlternateVoyageNumber(inttraSchedule.getAlternateVoyageNumber());
        schedule.setServiceName(inttraSchedule.getServiceName());
        schedule.setAllowsRORO(inttraSchedule.getAllowsRORO());
        schedule.setAllowsBreakbulk(inttraSchedule.getAllowsBreakbulk());

        schedule.setLoadPortType(inttraSchedule.getOriginPortType() != null ? inttraSchedule.getOriginPortType().getAttribute() : PortType.PORT_OF_LOAD.getAttribute());
        schedule.setLoadPortUnLocCode(inttraSchedule.getOriginUnloc());
        schedule.setLoadPortLocationId(inttraSchedule.getOriginLocationId());
        schedule.setLoadPortName(inttraSchedule.getOriginCityName());
        schedule.setLoadPortDepartureDate(inttraSchedule.getOriginDepartureDate() != null ? inttraSchedule.getOriginDepartureDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setLoadPortActualDepartureIndicator(toBooleanDefaultIfNull(inttraSchedule.getOriginDepartureDateActual(), false));
        schedule.setLoadPortArrivalDate(inttraSchedule.getOriginArrivalDate() != null ? inttraSchedule.getOriginArrivalDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setLoadPortActualArrivalIndicator(toBooleanDefaultIfNull(inttraSchedule.getOriginArrivalDateActual(), false));

        schedule.setDestinationPortType(inttraSchedule.getDestinationPortType() != null ? inttraSchedule.getDestinationPortType().getAttribute() : PortType.PORT_OF_DISCHARGE.getAttribute());
        schedule.setDestinationPortUnLocCode(inttraSchedule.getDestinationUnloc());
        schedule.setDestinationPortLocationId(inttraSchedule.getDestinationLocationId());
        schedule.setDestinationPortName(inttraSchedule.getDestinationCityName());
        schedule.setDestinationPortDepartureDate(inttraSchedule.getDestinationDepartureDate() != null ? inttraSchedule.getDestinationDepartureDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setDestinationPortActualDepartureIndicator(toBooleanDefaultIfNull(inttraSchedule.getDestinationDepartureDateActual(), false));
        schedule.setDestinationPortArrivalDate(inttraSchedule.getDestinationArrivalDate() != null ? inttraSchedule.getDestinationArrivalDate().format(DATE_TIME_FORMATTER) : null);
        schedule.setDestinationPortActualArrivalIndicator(toBooleanDefaultIfNull(inttraSchedule.getDestinationArrivalDateActual(), false));
        return schedule;
    }

    static Boolean checkLloydsCodeValid(String lloydsCode) {
        if (lloydsCode != null &&
                lloydsCode.length() == LLOYDS_CHARACTER_LIMIT &&
                !INVALID_LLOYDS_CODE.equals(lloydsCode)) {
            int sum = 0;
            for (int j = 0; j < LLOYDS_CHARACTER_LIMIT_INDEX; j++) {
                char c = lloydsCode.charAt(j);
                if ('0' <= c && c <= '9') {
                    sum += (c - 48) * (LLOYDS_CHARACTER_LIMIT - j);
                } else {
                    sum = 0;
                    break;
                }
            }
            return ((sum != 0) && ((sum % 10) == (lloydsCode.charAt(LLOYDS_CHARACTER_LIMIT_INDEX) - 48)));
        }
        return false;
    }

    public static ObjectMapper getObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_FORMATTER));
        objectMapper.registerModule(javaTimeModule);
        objectMapper.enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }

    public static boolean toBooleanDefaultIfNull(Boolean bool, boolean valueIfNull) {
        if (bool == null) {
            return valueIfNull;
        }
        return bool;
    }
}
