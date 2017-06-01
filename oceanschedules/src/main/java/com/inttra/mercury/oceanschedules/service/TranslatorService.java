package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.translator.DefaultScheduleTranslator;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslater;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import java.util.ArrayList;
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

    public List<Schedule> translateCarrierSchedules(String apiOwner, List<Map> scheduleData) {
        if(null != scheduleData) {
            return null;
        }
        if(ResourceOwner.INTTRA.getOwner().equals(apiOwner)) {
            ScheduleTranslater defaultScheduleTranslator = new DefaultScheduleTranslator();
            return translate(scheduleData, defaultScheduleTranslator);
        } else {
            return null;
        }
    }

    private <T> List<Schedule> translate(List<T> scheduleData, ScheduleTranslater scheduleTranslator) {
        List<Schedule> translatedSchedules = null;
        if(null != scheduleData && null != scheduleTranslator) {
            translatedSchedules = new ArrayList<>();
            for(T schedule : scheduleData) {
                Schedule translatedSchedule = new Schedule();
                translatedSchedule.setScac(scheduleTranslator.getScac(schedule));
                translatedSchedules.add(translatedSchedule);
            }
        }
        return translatedSchedules;
    }
}
