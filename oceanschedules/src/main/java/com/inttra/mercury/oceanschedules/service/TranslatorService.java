package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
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
 * handles transformation of schedules data from various sources to internal Schedule.class object
 */
@Slf4j
@Singleton
public class TranslatorService {

    private final Map<String, ScheduleTranslatorFunction> translatorFunctionMap;
    private final ScheduleTranslatorFunction elasticSearchScheduleTranslator;

    @Inject
    public TranslatorService(ApiAggregationStrategy apiAggregationStrategy) {
        translatorFunctionMap = apiAggregationStrategy.getTranslatorFunctionMap();
        elasticSearchScheduleTranslator = apiAggregationStrategy.
                getInttraScheduleTranslatorFunction();
    }

    /**
     * This method delegates handling of carrier schedule translation to corresponding methods based
     * on the owner of the resource for which the data originated
     *
     * @param serviceDiscoveryConfig the owner of the external resource which responded with the
     * corresponding schedule data
     * @param scheduleData returned schedule data from an external resource
     * @return a list of translated schedule objects
     */
    public List<Schedule> translateCarrierSchedules(ServiceDiscoveryConfig serviceDiscoveryConfig,
            List<Map> scheduleData) {
        List<Schedule> translatedSchedules;
        if (ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner())) {
            translatedSchedules = elasticSearchScheduleTranslator.translate(
                    extractDefaultCarrierScheduleResultHits(scheduleData));
            replaceCarrierIdWithScacCodes(translatedSchedules, serviceDiscoveryConfig.
                    getCarrierDataMapping());
        } else {
            String carrierIdKey = ApiAggregationStrategy.buildScheduleFunctionMapKey(
                    serviceDiscoveryConfig.getId());
            if (FunctionUtils.mapContainsKey(translatorFunctionMap, carrierIdKey)) {
                String carrierId = serviceDiscoveryConfig.getId();
                ScheduleTranslatorFunction translatorFunction = translatorFunctionMap.get(
                        ApiAggregationStrategy.buildScheduleFunctionMapKey(carrierId));
                translatedSchedules = translatorFunction.translate(scheduleData);
            } else {
                log.error(
                        "translateCarrierSchedules() -> no translator available to interpret schedule data");
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE);
            }
        }
        return translatedSchedules;
    }

    /**
     * this method replaces the carrierId's found in elastic-search responses with the appropriate
     * scac codes since elastic-search has no understanding of scac codes
     *
     * @param scheduleData
     * @param carrierToCarrierDataMapping
     */
    private void replaceCarrierIdWithScacCodes(List<Schedule> scheduleData,
            Map<String, CarrierData> carrierToCarrierDataMapping) {
        if (null != scheduleData && null != carrierToCarrierDataMapping) {
            scheduleData.stream().forEach((Schedule schedule) -> {
                String carrierId = schedule.getScac();
                if (FunctionUtils.mapContainsKey(carrierToCarrierDataMapping, carrierId)) {
                    schedule.setScac(carrierToCarrierDataMapping.get(carrierId).getScacCode());
                }
            });
        }
    }

    private List<Map> extractDefaultCarrierScheduleResultHits(
            List<Map> scheduleDataMap) {
        if (null != scheduleDataMap && !scheduleDataMap.isEmpty()) {
            Map scheduleData = scheduleDataMap.get(0);
            if (FunctionUtils.mapContainsKey(scheduleData, InttraScheduleDataResponse.HITS.
                    getAttribute())) {
                HashMap outerHitsAttribute = (HashMap) scheduleData.get(
                        InttraScheduleDataResponse.HITS.getAttribute());
                if (FunctionUtils.mapContainsKey(outerHitsAttribute,
                        InttraScheduleDataResponse.HITS.getAttribute())) {
                    return (ArrayList) outerHitsAttribute.get(InttraScheduleDataResponse.HITS.
                            getAttribute());
                }
            }
        }
        log.error("translateDefaultCarrierSchedules() -> no schedule data found in results");
        return null;
    }
}
