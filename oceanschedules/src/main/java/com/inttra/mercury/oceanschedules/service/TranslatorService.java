package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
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

    /**
     * This method delegates handling of carrier schedule translation to
     * corresponding methods based on the owner of the resource for which the
     * data originated
     *
     * @param apiOwner the owner of the external resource which responded with
     * the corresponding schedule data
     * @param scheduleData returned schedule data from an external resource
     * @return a list of translated schedule objects
     */
    public List<Schedule> translateCarrierSchedules(String apiOwner, List<Map> scheduleData) {
        if (ResourceOwner.HAMBURG_SUD.getOwner().equals(apiOwner)) {
            return translateHamburgSudCarrierSchedules(scheduleData);
        } else if (ResourceOwner.INTTRA.getOwner().equals(apiOwner)) {
            return translateDefaultCarrierSchedules(scheduleData.get(0));
        } else {
            log.error("translateCarrierSchedules() -> no translator available to interpret schedule data");
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE);
        }
    }

    /**
     * this method replaces the carrierId's found in elastic-search responses
     * with the appropriate scac codes since elastic-search has no understanding
     * of scac codes
     *
     * @param scheduleData
     * @param carrierToScacMapping
     */
    public void replaceCarrierIdWithScacCodes(List<Schedule> scheduleData, Map<String, String> carrierToScacMapping) {
        if (null != scheduleData && null != carrierToScacMapping) {
            scheduleData.stream().forEach((Schedule schedule) -> {
                String scacCode = carrierToScacMapping.get(schedule.getScac());
                schedule.setScac(scacCode);
            });
        }
    }

    private List<Schedule> translateDefaultCarrierSchedules(Map scheduleData) {
        ScheduleTranslatorFunction translatorFunction = new ScheduleTranslatorFunction(new DefaultScheduleTranslator());
        if (FunctionUtils.mapContainsKey(scheduleData, InttraScheduleDataResponse.HITS.getAttribute())) {
            HashMap outerHitsAttribute = (HashMap) scheduleData.get(InttraScheduleDataResponse.HITS.getAttribute());
            if (FunctionUtils.mapContainsKey(outerHitsAttribute, InttraScheduleDataResponse.HITS.getAttribute())) {
                List<Map> innerHitsAttribute = (ArrayList) outerHitsAttribute.get(InttraScheduleDataResponse.HITS.getAttribute());
                return translatorFunction.apply(innerHitsAttribute);
            }
        }
        log.error("translateDefaultCarrierSchedules() -> no schedule data found in results");
        return null;
    }

    private List<Schedule> translateHamburgSudCarrierSchedules(List<Map> scheduleData) {
        ScheduleTranslatorFunction translatorFunction = new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator());
        return translatorFunction.apply(scheduleData);
    }
}
