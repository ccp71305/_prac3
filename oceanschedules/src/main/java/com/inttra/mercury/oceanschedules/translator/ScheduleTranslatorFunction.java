package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * handles translation of schedule objects based on provided ScheduleTranslator
 * ScheduleTranslator is set based on schedule data source
 *
 */
public class ScheduleTranslatorFunction implements Function<List<Map>, List<Schedule>> {

    private final ScheduleTranslator scheduleTranslator;

    public ScheduleTranslatorFunction(ScheduleTranslator scheduleTranslator) {
        this.scheduleTranslator = scheduleTranslator;
    }

    /**
     * this method executes the supplied ScheduleTranslator function in the
     * constructor on the list of schedule data and returns the inttra canonical
     * representation
     *
     * @param scheduleDataList
     */
    @Override
    public List<Schedule> apply(List<Map> scheduleDataList) {
        List<Schedule> scheduleList = new ArrayList<>();
        if (null != scheduleDataList) {
            scheduleDataList.stream().parallel()
                    .map((Map scheduleMap) -> {
                        Schedule translatedSchedule = extractScheduleTranslation(scheduleMap);
                        List<Map> transportLegs = scheduleTranslator.getTransportLegs(scheduleMap);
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
        if (null == scheduleTranslator) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE);
        }
        if (null != scheduleMap) {
            Schedule translatedSchedule = new Schedule();
            translatedSchedule.setScac(scheduleTranslator.getScac(scheduleMap));
            translatedSchedule.setCarrierName(scheduleTranslator.getCarrierName(scheduleMap));
            translatedSchedule.setServiceName(scheduleTranslator.getServiceName(scheduleMap));
            translatedSchedule.setVesselName(scheduleTranslator.getVesselName(scheduleMap));
            translatedSchedule.setVoyageNumber(scheduleTranslator.getVoyageNumber(scheduleMap));
            translatedSchedule.setImoNumber(scheduleTranslator.getImoNumber(scheduleMap));
            translatedSchedule.setOriginUnloc(scheduleTranslator.getOriginUnloc(scheduleMap));
            translatedSchedule.setOriginCountry(scheduleTranslator.getOriginCountry(scheduleMap));
            translatedSchedule.setOriginCityName(scheduleTranslator.getOriginCityName(scheduleMap));
            translatedSchedule.setOriginSubdivision(scheduleTranslator.getOriginSubdivision(scheduleMap));
            translatedSchedule.setOriginTerminal(scheduleTranslator.getOriginTerminal(scheduleMap));
            translatedSchedule.setDestinationUnloc(scheduleTranslator.getDestinationUnloc(scheduleMap));
            translatedSchedule.setDestinationCountry(scheduleTranslator.getDestinationCountry(scheduleMap));
            translatedSchedule.setDestinationCityName(scheduleTranslator.getDestinationCityName(scheduleMap));
            translatedSchedule.setDestinationSubdivision(scheduleTranslator.getDestinationSubdivision(scheduleMap));
            translatedSchedule.setDestinationTerminal(scheduleTranslator.getDestinationTerminal(scheduleMap));
            translatedSchedule.setOriginDepartureDate(scheduleTranslator.getOriginDepartureDate(scheduleMap));
            translatedSchedule.setDestinationArrivalDate(scheduleTranslator.getDestinationArrivalDate(scheduleMap));
            translatedSchedule.setEstimatedTerminalCutoff(scheduleTranslator.getEstimatedTerminalCutoff(scheduleMap));
            translatedSchedule.setTerminalCutoff(scheduleTranslator.getTerminalCutoff(scheduleMap));
            translatedSchedule.setBkCutoff(scheduleTranslator.getBkCutoff(scheduleMap));
            translatedSchedule.setSiCutoff(scheduleTranslator.getSiCutoff(scheduleMap));
            translatedSchedule.setHazBkCutoff(scheduleTranslator.getHazBkCutoff(scheduleMap));
            translatedSchedule.setVgmCutoff(scheduleTranslator.getVgmCutoff(scheduleMap));
            translatedSchedule.setReeferCutoff(scheduleTranslator.getReeferCutoff(scheduleMap));
            translatedSchedule.setTotalDuration(scheduleTranslator.getTotalDuration(scheduleMap));
            translatedSchedule.setScheduleType(scheduleTranslator.getScheduleType(scheduleMap));
            return translatedSchedule;
        } else {
            return null;
        }
    }

    private void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
        if (null != translatedSchedule) {
            TransportLegTranslator transportLegTranslator = scheduleTranslator.getTransportLegTranslator();
            TransportLegTranslatorFunction transportLegTranslatorFunction = new TransportLegTranslatorFunction(transportLegTranslator);
            List<TransportLeg> translatedTransportLegs = transportLegTranslatorFunction.apply(transportLegs);
            if (null != translatedTransportLegs) {
                translatedSchedule.setLegs(translatedTransportLegs);
            } else {
                translatedSchedule.setLegs(Collections.EMPTY_LIST);
            }
        }
    }
}
