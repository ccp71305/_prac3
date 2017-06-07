package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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

    @Override
    public List<Schedule> apply(List<Map> scheduleDataHits) {
        List<Schedule> scheduleList = new ArrayList<>();
        scheduleDataHits.stream().parallel()
                .map((Map scheduleDataHit) -> {
                    Schedule translatedSchedule = extractScheduleTranslation(scheduleDataHit);
                    List<Map> transportLegs = scheduleTranslator.getTransportLegs(scheduleDataHit);
                    applyTransportLegTranslation(translatedSchedule, transportLegs);
                    return translatedSchedule;
                }).forEachOrdered((Schedule translatedSchedule) -> {
            scheduleList.add(translatedSchedule);
        });
        return scheduleList;
    }

    private Schedule extractScheduleTranslation(Map scheduleDataHit) {
        Schedule translatedSchedule = new Schedule();
        translatedSchedule.setScac(scheduleTranslator.getScac(scheduleDataHit));
        translatedSchedule.setCarrierName(scheduleTranslator.getCarrierName(scheduleDataHit));
        translatedSchedule.setServiceName(scheduleTranslator.getServiceName(scheduleDataHit));
        translatedSchedule.setVesselName(scheduleTranslator.getVesselName(scheduleDataHit));
        translatedSchedule.setVoyageNumber(scheduleTranslator.getVoyageNumber(scheduleDataHit));
        translatedSchedule.setImoNumber(scheduleTranslator.getImoNumber(scheduleDataHit));
        translatedSchedule.setOriginUnloc(scheduleTranslator.getOriginUnloc(scheduleDataHit));
        translatedSchedule.setOriginCountry(scheduleTranslator.getOriginCountry(scheduleDataHit));
        translatedSchedule.setOriginCityName(scheduleTranslator.getOriginCityName(scheduleDataHit));
        translatedSchedule.setOriginSubdivision(scheduleTranslator.getOriginSubdivision(scheduleDataHit));
        translatedSchedule.setOriginTerminal(scheduleTranslator.getOriginTerminal(scheduleDataHit));
        translatedSchedule.setDestinationUnloc(scheduleTranslator.getDestinationUnloc(scheduleDataHit));
        translatedSchedule.setDestinationCountry(scheduleTranslator.getDestinationCountry(scheduleDataHit));
        translatedSchedule.setDestinationCityName(scheduleTranslator.getDestinationCityName(scheduleDataHit));
        translatedSchedule.setDestinationSubdivision(scheduleTranslator.getDestinationSubdivision(scheduleDataHit));
        translatedSchedule.setDestinationTerminal(scheduleTranslator.getDestinationTerminal(scheduleDataHit));
        translatedSchedule.setOriginDepartureDate(scheduleTranslator.getOriginDepartureDate(scheduleDataHit));
        translatedSchedule.setDestinationArrivalDate(scheduleTranslator.getDestinationArrivalDate(scheduleDataHit));
        translatedSchedule.setTerminalCutoff(scheduleTranslator.getTerminalCutoff(scheduleDataHit));
        translatedSchedule.setBkCutoff(scheduleTranslator.getBkCutoff(scheduleDataHit));
        translatedSchedule.setSiCutoff(scheduleTranslator.getSiCutoff(scheduleDataHit));
        translatedSchedule.setHazBkCutoff(scheduleTranslator.getHazBkCutoff(scheduleDataHit));
        translatedSchedule.setVgmCutoff(scheduleTranslator.getVgmCutoff(scheduleDataHit));
        translatedSchedule.setReeferCutoff(scheduleTranslator.getReeferCutoff(scheduleDataHit));
        translatedSchedule.setTotalDuration(scheduleTranslator.getTotalDuration(scheduleDataHit));
        return translatedSchedule;
    }

    private void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
        TransportLegTranslator transportLegTranslator = scheduleTranslator.getTransportLegTranslator();
        TransportLegTranslatorFunction transportLegTranslatorFunction = new TransportLegTranslatorFunction(transportLegTranslator);
        List<TransportLeg> translatedTransportLegs = transportLegTranslatorFunction.apply(transportLegs);
        if(null != translatedTransportLegs) {
            translatedSchedule.setLegs(translatedTransportLegs);
        } else {
            translatedSchedule.setLegs(Collections.EMPTY_LIST);
        }
    }
}
