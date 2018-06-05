package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

/**
 * handles translation of schedule objects based on provided ScheduleTranslator ScheduleTranslator
 * is set based on schedule data source
 *
 * @param <T>
 * @param <R>
 */
@Slf4j
public class ScheduleTranslatorFunction implements
        TranslatorFunction<List<Map>, List<Schedule>> {

    /**
     * this method executes the supplied ScheduleTranslator function in the constructor on the list
     * of schedule data and returns the inttra canonical representation
     *
     * @param scheduleDataList
     * @return
     */
    @Override
    public final List<Schedule> translate(List<Map> scheduleDataList) {
        List<Schedule> scheduleList = new ArrayList<>();
        if (null != scheduleDataList) {
            scheduleDataList.stream().parallel()
                    .map((Map scheduleMap) -> {
                        Schedule translatedSchedule = extractScheduleTranslation(scheduleMap);
                        List<Map<String, Object>> transportLegs = getTransportLegs(scheduleMap);
                        applyTransportLegTranslation(translatedSchedule, transportLegs);
                        return translatedSchedule;
                    }).filter(Objects::nonNull)
                    .forEachOrdered((Schedule translatedSchedule) -> {
                        scheduleList.add(translatedSchedule);
                    });
        }
        return scheduleList;
    }

    private Schedule extractScheduleTranslation(Map scheduleMap) {
        if (null != scheduleMap) {
            Schedule translatedSchedule = new Schedule();
            translatedSchedule.setScac(getScac(scheduleMap));
            translatedSchedule.setCarrierName(getCarrierName(scheduleMap));
            translatedSchedule.setServiceName(getServiceName(scheduleMap));
            translatedSchedule.setVesselName(getVesselName(scheduleMap));
            translatedSchedule.setVoyageNumber(getVoyageNumber(scheduleMap));
            translatedSchedule.setImoNumber(getImoNumber(scheduleMap));
            translatedSchedule.setOriginUnloc(getOriginUnloc(scheduleMap));
            translatedSchedule.setOriginCountry(getOriginCountry(scheduleMap));
            translatedSchedule.setOriginCityName(getOriginCityName(scheduleMap));
            translatedSchedule.setOriginSubdivision(getOriginSubdivision(
                    scheduleMap));
            translatedSchedule.setOriginTerminal(getOriginTerminal(scheduleMap));
            translatedSchedule.setDestinationUnloc(getDestinationUnloc(
                    scheduleMap));
            translatedSchedule.setDestinationCountry(getDestinationCountry(
                    scheduleMap));
            translatedSchedule.setDestinationCityName(getDestinationCityName(
                    scheduleMap));
            translatedSchedule.setDestinationSubdivision(
                    getDestinationSubdivision(scheduleMap));
            translatedSchedule.setDestinationTerminal(getDestinationTerminal(
                    scheduleMap));
            translatedSchedule.setOriginDepartureDate(getOriginDepartureDate(
                    scheduleMap));
            translatedSchedule.setDestinationArrivalDate(
                    getDestinationArrivalDate(scheduleMap));
            translatedSchedule.setEstimatedTerminalCutoff(
                    getEstimatedTerminalCutoff(scheduleMap));
            translatedSchedule.setTerminalCutoff(getTerminalCutoff(scheduleMap));
            translatedSchedule.setBkCutoff(getBkCutoff(scheduleMap));
            translatedSchedule.setSiCutoff(getSiCutoff(scheduleMap));
            translatedSchedule.setHazBkCutoff(getHazBkCutoff(scheduleMap));
            translatedSchedule.setVgmCutoff(getVgmCutoff(scheduleMap));
            translatedSchedule.setReeferCutoff(getReeferCutoff(scheduleMap));
            translatedSchedule.setTotalDuration(getTotalDuration(scheduleMap));
            translatedSchedule.setScheduleType(getScheduleType(scheduleMap));
            return translatedSchedule;
        } else {
            return null;
        }
    }

    private void applyTransportLegTranslation(Schedule translatedSchedule,
            List<Map<String, Object>> transportLegs) {
        if (null != translatedSchedule) {
            TransportLegTranslatorFunction transportLegTranslator =
                    getTransportLegTranslatorFunction();
            List<TransportLeg> translatedTransportLegs = transportLegTranslator.translate(
                    transportLegs);
            if (null != translatedTransportLegs) {
                translatedSchedule.setLegs(translatedTransportLegs);
            } else {
                translatedSchedule.setLegs(Collections.EMPTY_LIST);
            }
        }
    }

    /**
     * Override this method to add custom extraction logic around complex carrier payloads
     *
     * @param scheduleDataMap
     * @return
     */
    public List<Map> extractPayloadResults(List<Map> scheduleDataMap) {
        return scheduleDataMap;
    }

    public String getScac(Map<String, Object> object) {
        return null;
    }

    public String getCarrierName(Map<String, Object> object) {
        return null;
    }

    public String getServiceName(Map<String, Object> object) {
        return null;
    }

    public String getVesselName(Map<String, Object> object) {
        return null;
    }

    public String getVoyageNumber(Map<String, Object> object) {
        return null;
    }

    public String getImoNumber(Map<String, Object> object) {
        return null;
    }

    public String getOriginUnloc(Map<String, Object> object) {
        return null;
    }

    public String getOriginCountry(Map<String, Object> object) {
        return null;
    }

    public String getOriginCityName(Map<String, Object> object) {
        return null;
    }

    public String getOriginSubdivision(Map<String, Object> object) {
        return null;
    }

    public String getOriginTerminal(Map<String, Object> object) {
        return null;
    }

    public String getDestinationUnloc(Map<String, Object> object) {
        return null;
    }

    public String getDestinationCountry(Map<String, Object> object) {
        return null;
    }

    public String getDestinationSubdivision(Map<String, Object> object) {
        return null;
    }

    public String getDestinationCityName(Map<String, Object> object) {
        return null;
    }

    public String getDestinationTerminal(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getOriginDepartureDate(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getDestinationArrivalDate(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getEstimatedTerminalCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getTerminalCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getBkCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getSiCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getHazBkCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getVgmCutoff(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getReeferCutoff(Map<String, Object> object) {
        return null;
    }

    public Integer getTotalDuration(Map<String, Object> object) {
        return null;
    }

    public String getScheduleType(Map<String, Object> object) {
        return null;
    }

    public List<Map<String, Object>> getTransportLegs(Map<String, Object> object) {
        return null;
    }

    public TransportLegTranslatorFunction getTransportLegTranslatorFunction() {
        return null;
    }
}
