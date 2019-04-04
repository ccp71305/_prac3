package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.util.ScheduleType;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

import static com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper.verifyAndParseDate;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.MARFRET_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.BK_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.CARRIER_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.HAZ_BK_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.IMO_NUMBER;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.LEGS;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.REEFER_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SCAC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SERVICE_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SI_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.TERMINAL_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VESSEL_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VGM_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VOYAGE_NUMBER;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.calculateTransitDuration;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.extractListOfMapAttributes;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.extractSingleMapAttribute;

/**
 * handles data extraction from wec lines schedule data
 *
 */
public class MarfretScheduleTranslatorFunction extends ScheduleTranslatorFunction {

    private final WecLinesTransportLegTranslatorFunction legMapper = new WecLinesTransportLegTranslatorFunction();

    /**
     * Customized mapping for Marfret to INTTRA schedules
     * Marfret send direct and transshipment schedules in separate lists
     * The method will process each list and merge results into one list of
     * INTTRA Schedules
     *
     * @param externalScheduleList - List of schedules returned by Marfret's OS API
     * @return List<Schedule> - List of INTTRA schedules
     */
    @Override
    public List<Schedule> translate(List<Map> externalScheduleList) {
        List<Schedule> scheduleList = new ArrayList<>();
        if (externalScheduleList != null) {
            BiFunction<Map, String, Schedule> mapper = (externalMap, scheduleType) -> directMapper(externalMap, scheduleType);
            scheduleList.addAll(mapSchedules(externalScheduleList, mapper, ScheduleType.DIRECT.getType()));

            mapper = (externalMap, scheduleType) -> transshipmentMapper(externalMap, scheduleType);
            scheduleList.addAll(mapSchedules(externalScheduleList, mapper, ScheduleType.TRANSSHIPMENT.getType()));
        }
        return scheduleList;
    }

    private List<Schedule> mapSchedules(List<Map> externalScheduleList, BiFunction<Map, String, Schedule> mapper, String scheduleType) {
        List<Schedule> inttraSchedules = new ArrayList<>();
        List<Map> externalSchedules = (List<Map>)externalScheduleList.get(0).getOrDefault(scheduleType, new ArrayList<>());;
        externalSchedules.stream().parallel()
                .map((Map scheduleMap) -> {
                    Schedule translatedSchedule = mapper.apply(scheduleMap, scheduleType);
                    return translatedSchedule;
                }).filter(Objects::nonNull)
                .forEachOrdered((Schedule translatedSchedule) -> {
                    inttraSchedules.add(translatedSchedule);
                });

        return inttraSchedules;
    }

    private Schedule directMapper(Map externalScheduleMap, String scheduleType) {
        if (externalScheduleMap == null) {
            return null;
        }
        Schedule inttraSchedule = new Schedule();
        inttraSchedule.setScac(getScac(externalScheduleMap));
        inttraSchedule.setCarrierName(getCarrierName(externalScheduleMap));
        inttraSchedule.setServiceName(getServiceName(externalScheduleMap));
        inttraSchedule.setVesselName(getVesselName(externalScheduleMap));
        inttraSchedule.setVoyageNumber(getVoyageNumber(externalScheduleMap));
        inttraSchedule.setImoNumber(getImoNumber(externalScheduleMap));
        inttraSchedule.setOriginUnloc(getOriginUnloc(externalScheduleMap));
        inttraSchedule.setOriginTerminal(getOriginTerminal(externalScheduleMap));
        inttraSchedule.setDestinationUnloc(getDestinationUnloc(externalScheduleMap));
        inttraSchedule.setDestinationTerminal(getDestinationTerminal(externalScheduleMap));
        inttraSchedule.setOriginDepartureDate(getOriginDepartureDate(externalScheduleMap));
        inttraSchedule.setDestinationArrivalDate(getDestinationArrivalDate(externalScheduleMap));
        inttraSchedule.setTerminalCutoff(getTerminalCutoff(externalScheduleMap));
        inttraSchedule.setBkCutoff(getBkCutoff(externalScheduleMap));
        inttraSchedule.setSiCutoff(getSiCutoff(externalScheduleMap));
        inttraSchedule.setHazBkCutoff(getHazBkCutoff(externalScheduleMap));
        inttraSchedule.setVgmCutoff(getVgmCutoff(externalScheduleMap));
        inttraSchedule.setReeferCutoff(getReeferCutoff(externalScheduleMap));
        inttraSchedule.setTotalDuration(getTotalDuration(externalScheduleMap));
        inttraSchedule.setScheduleType(scheduleType);
        return inttraSchedule;
    }

    private Schedule transshipmentMapper(Map externalScheduleMap, String scheduleType) {
        Schedule inttraSchedule = directMapper(externalScheduleMap, scheduleType);
        if (inttraSchedule != null) {
            List<Map<String, Object>> transportLegs = getTransportLegs(externalScheduleMap);
            List<TransportLeg> translatedTransportLegs = legMapper.translate(transportLegs);
            if (translatedTransportLegs != null) {
                inttraSchedule.setLegs(translatedTransportLegs);
            } else {
                inttraSchedule.setLegs(Collections.EMPTY_LIST);
            }
        }
        return inttraSchedule;
    }

    @Override
    public String getScac(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, SCAC.getAttribute());
    }

    @Override
    public String getCarrierName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, CARRIER_NAME.getAttribute());
    }

    @Override
    public String getServiceName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, SERVICE_NAME.getAttribute());
    }

    @Override
    public String getVesselName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, VESSEL_NAME.getAttribute());
    }

    @Override
    public String getVoyageNumber(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, VOYAGE_NUMBER.getAttribute());
    }

    @Override
    public String getImoNumber(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, IMO_NUMBER.getAttribute());
    }

    @Override
    public String getOriginUnloc(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, ORIGIN_UNLOC.getAttribute());
    }

    @Override
    public String getOriginTerminal(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, ORIGIN_TERMINAL.getAttribute());
    }

    @Override
    public String getDestinationUnloc(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, DESTINATION_UNLOC.getAttribute());
    }

    @Override
    public String getDestinationTerminal(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, DESTINATION_TERMINAL.getAttribute());
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String, Object> scheduleData) {
        String terminalCutoff = extractSingleMapAttribute().apply(scheduleData,
                TERMINAL_CUTOFF.getAttribute());
        return verifyAndParseDate(terminalCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String, Object> scheduleData) {
        String bkCutoff = extractSingleMapAttribute().apply(scheduleData,
                BK_CUTOFF.getAttribute());
        return verifyAndParseDate(bkCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String, Object> scheduleData) {
        String siCutoff = extractSingleMapAttribute().apply(scheduleData,
                SI_CUTOFF.getAttribute());
        return verifyAndParseDate(siCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String, Object> scheduleData) {
        String hazBkCutoff = extractSingleMapAttribute().apply(scheduleData,
                HAZ_BK_CUTOFF.getAttribute());
        return verifyAndParseDate(hazBkCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String, Object> scheduleData) {
        String vgmCutoff = extractSingleMapAttribute().apply(scheduleData,
                VGM_CUTOFF.getAttribute());
        return verifyAndParseDate(vgmCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String, Object> scheduleData) {
        String reeferCutoff = extractSingleMapAttribute().apply(scheduleData,
                REEFER_CUTOFF.getAttribute());
        return verifyAndParseDate(reeferCutoff, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String, Object> scheduleData) {
        String originDepartureDate = extractSingleMapAttribute().apply(scheduleData,
                ORIGIN_DEPARTURE_DATE.getAttribute());
        return verifyAndParseDate(originDepartureDate, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String, Object> scheduleData) {
        String destinationArrivalDate = extractSingleMapAttribute().
                apply(scheduleData, DESTINATION_ARRIVAL_DATE.getAttribute());
        return verifyAndParseDate(destinationArrivalDate, MARFRET_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public Integer getTotalDuration(Map scheduleDataHit) {
        return calculateTransitDuration().apply(getOriginDepartureDate(
                scheduleDataHit), getDestinationArrivalDate(scheduleDataHit));
    }

    @Override
    public List<Map<String, Object>> getTransportLegs(Map<String, Object> scheduleData) {
        List<Map<String, Object>> transportLegs = extractListOfMapAttributes().apply(
                scheduleData, LEGS.getAttribute());
        return transportLegs;
    }

}
