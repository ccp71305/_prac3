package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.translator.*;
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
@Singleton
public class TranslatorService {

    private Map<String, ScheduleTranslatorFunction> translatorFunctionMap;

    public TranslatorService() {
        initializeScheduleTranslatorMap();
    }

    private void initializeScheduleTranslatorMap() {
        translatorFunctionMap = new HashMap<>();
        translatorFunctionMap.put(ResourceOwner.INTTRA.getOwner(), new ScheduleTranslatorFunction(new DefaultScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.HAMBURG_SUD.getOwner(), new ScheduleTranslatorFunction(new HamburgSudScheduleTranslator()));
        translatorFunctionMap.put(ResourceOwner.TEST_CARRIER.getOwner(), new ScheduleTranslatorFunction(new TestCarrierTranslator()));
    }

    /**
     * This method delegates handling of carrier schedule translation to
     * corresponding methods based on the owner of the resource for which the
     * data originated
     *
     * @param serviceDiscoveryConfig the owner of the external resource which
     * responded with the corresponding schedule data
     * @param scheduleData returned schedule data from an external resource
     * @return a list of translated schedule objects
     */
    public List<Schedule> translateCarrierSchedules(ServiceDiscoveryConfig serviceDiscoveryConfig, List<Map> scheduleData) {
        if (serviceDiscoveryConfig != null && FunctionUtils.mapContainsKey(translatorFunctionMap, serviceDiscoveryConfig.getOwner())) {
            String apiOwner = serviceDiscoveryConfig.getOwner();
            ScheduleTranslatorFunction translatorFunction = translatorFunctionMap.get(apiOwner);
            List<Schedule> translatedSchedules;
            if (ResourceOwner.INTTRA.getOwner().equals(apiOwner)) {
                translatedSchedules = translatorFunction.apply(extractDefaultCarrierScheduleResultHits(scheduleData));
            } else {
                translatedSchedules = translatorFunction.apply(scheduleData);
            }
            replaceCarrierIdWithScacCodes(translatedSchedules, serviceDiscoveryConfig.getScacCodeMapping());
            return translatedSchedules;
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
    private void replaceCarrierIdWithScacCodes(List<Schedule> scheduleData, Map<String, String> carrierToScacMapping) {
        if (null != scheduleData && null != carrierToScacMapping) {
            scheduleData.stream().forEach((Schedule schedule) -> {
                String scacCode = schedule.getScac();
                if (FunctionUtils.mapContainsKey(carrierToScacMapping, scacCode)) {
                    schedule.setScac(carrierToScacMapping.get(scacCode));
                }
            });
        }
    }

    private List<Map> extractDefaultCarrierScheduleResultHits(List<Map> scheduleDataMap) {
        if (null != scheduleDataMap && !scheduleDataMap.isEmpty()) {
            Map scheduleData = scheduleDataMap.get(0);
            if (FunctionUtils.mapContainsKey(scheduleData, InttraScheduleDataResponse.HITS.getAttribute())) {
                HashMap outerHitsAttribute = (HashMap) scheduleData.get(InttraScheduleDataResponse.HITS.getAttribute());
                if (FunctionUtils.mapContainsKey(outerHitsAttribute, InttraScheduleDataResponse.HITS.getAttribute())) {
                    return (ArrayList) outerHitsAttribute.get(InttraScheduleDataResponse.HITS.getAttribute());
                }
            }
        }
        log.error("translateDefaultCarrierSchedules() -> no schedule data found in results");
        return null;
    }
}
