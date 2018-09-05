package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.*;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * handles data extraction from elastic-search schedule data
 */
@Slf4j
public class ElasticSearchScheduleTranslatorFunction extends ScheduleTranslatorFunction {

    @Override
    public List<Map> extractPayloadResults(List<Map> scheduleDataMap) {
        if (scheduleDataMap != null && !scheduleDataMap.isEmpty()) {
            Map scheduleData = scheduleDataMap.get(0);
            if (mapContainsKey(scheduleData, InttraScheduleDataResponse.HITS.
                    getAttribute())) {
                HashMap outerHitsAttribute = (HashMap) scheduleData.get(
                        InttraScheduleDataResponse.HITS.getAttribute());
                if (mapContainsKey(outerHitsAttribute,
                        InttraScheduleDataResponse.HITS.getAttribute())) {
                    return (ArrayList) outerHitsAttribute.get(InttraScheduleDataResponse.HITS.
                            getAttribute());
                }
            }
        }
        log.debug("extractPayloadResults() -> no resolved schedules found in results");
        return null;
    }

    @Override
    public String getScac(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.CARRIER_ID.getAttribute());
    }

    @Override
    public String getCarrierName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.COMPANY_NAME.getAttribute());
    }

    @Override
    public String getServiceName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.SERVICE_NAME.getAttribute());
    }

    @Override
    public String getVesselName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.VESSEL_NAME.getAttribute());
    }

    @Override
    public String getVoyageNumber(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.VOYAGE_NUMBER.getAttribute());
    }

    @Override
    public String getImoNumber(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.LLOYDS_NUMBER.getAttribute());
    }

    @Override
    public String getOriginUnloc(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.ORIGIN_UNLOC_CODE.getAttribute());
    }

    @Override
    public String getDestinationUnloc(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.DESTINATION_UNLOC_CODE.getAttribute());
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map scheduleDataHit) {
        String originDepartureDate = extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.ORIGIN_DEPARTURE_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(originDepartureDate,
                TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(originDepartureDate,
                    TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map scheduleDataHit) {
        String destinationArrivalDate = extractAttributeFromSourceAttribute(scheduleDataHit,
                InttraScheduleDataResponse.DESTINATION_ARRIVAL_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(destinationArrivalDate,
                TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(destinationArrivalDate,
                    TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public Integer getTotalDuration(Map scheduleDataHit) {
        return FunctionUtils.calculateTransitDuration().apply(getOriginDepartureDate(
                scheduleDataHit), getDestinationArrivalDate(scheduleDataHit));
    }

    @Override
    public String getScheduleType(Map scheduleDataHit) {
        if (scheduleDataHit == null) {
            return null;
        }
        if (getTransportLegs(scheduleDataHit).size() > 0) {
            return ScheduleType.TRANSSHIPMENT.getType();
        }
        return ScheduleType.UNSPECIFIED.getType();
    }

    @Override
    public TransportLegTranslatorFunction getTransportLegTranslatorFunction() {
        return new ElasticSearchTransportLegTranslatorFunction();
    }

    /**
     * This method returns transshipment legs
     *
     * @param scheduleMap - Map representing a schedule
     * @return List of maps representing transhipment legs
     */
    @Override
    public List<Map<String, Object>> getTransportLegs(Map<String, Object> scheduleMap) {
        Map sourceScheduleMap = getSourceAttribute(scheduleMap);
        List<Map<String, Object>> transportLegs = FunctionUtils.extractListOfMapAttributes().apply(
                sourceScheduleMap, InttraScheduleDataResponse.LEGS.getAttribute());
        return transportLegs;
    }

    private String extractAttributeFromSourceAttribute(Map scheduleDataHit, String attribute) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if (null != sourceAttribute && mapContainsKey(sourceAttribute, attribute)) {
            return sourceAttribute.get(attribute).toString();
        }
        return null;
    }

    private HashMap getSourceAttribute(Map scheduleDataHit) {
        if (mapContainsKey(scheduleDataHit, InttraScheduleDataResponse.SOURCE.
                getAttribute())) {
            return (HashMap) scheduleDataHit.get(InttraScheduleDataResponse.SOURCE.getAttribute());
        }
        return null;
    }

}
