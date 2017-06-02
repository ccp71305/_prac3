package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.translator.DefaultScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.HamburgSudScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * handles transformation of schedules data from various sources to internal
 * Schedule.class object
 *
 */
@Slf4j
public class TranslatorService {

    public TranslatorService() {
    }

    public List<Schedule> translateDefaultCarrierSchedules(String apiOwner, Map scheduleData) {
        ScheduleTranslatorFunction translatorFunction = new ScheduleTranslatorFunction(new DefaultScheduleTranslator());
        if(FunctionUtils.mapContainsKey(scheduleData, InttraScheduleDataResponse.HITS.getAttribute())) {
            HashMap outerHitsAttribute = (HashMap) scheduleData.get(InttraScheduleDataResponse.HITS.getAttribute());
            if(FunctionUtils.mapContainsKey(outerHitsAttribute, InttraScheduleDataResponse.HITS.getAttribute())) {
                List<Map> innerHitsAttribute = (ArrayList) scheduleData.get(InttraScheduleDataResponse.HITS.getAttribute());
                return translatorFunction.apply(innerHitsAttribute);
            }
        }
        log.error("translateDefaultCarrierSchedules() -> no schedule data found in results");
        return null;
    }
    
    public List<Schedule> translateCarrierSchedules(String apiOwner, List<Map> scheduleData) {
        ScheduleTranslatorFunction translatorFunction;
        if(ResourceOwner.HAMBURG_SUD.getOwner().equals(apiOwner)) {
            translatorFunction = new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator());
            return translatorFunction.apply(scheduleData);
        } else {
            log.error("translateCarrierSchedules() -> no registered carrier exists to translate results");
            return null;
        }
    }
}
