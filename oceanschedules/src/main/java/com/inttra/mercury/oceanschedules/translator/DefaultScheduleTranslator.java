package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * handles data extraction from elastic-search schedule data
 */
@Slf4j
public class DefaultScheduleTranslator implements ScheduleTranslator<Map> {

    public DefaultScheduleTranslator() {
    }

    @Override
    public String getScac(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.CARRIER_ID.getAttribute());
    }

    @Override
    public String getCarrierName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.COMPANY_NAME.getAttribute());
    }

    @Override
    public String getServiceName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.SERVICE_NAME.getAttribute());
    }

    @Override
    public String getVesselName(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.VESSEL_NAME.getAttribute());
    }

    @Override
    public String getVoyageNumber(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.VOYAGE_NUMBER.getAttribute());
    }

    @Override
    public String getImoNumber(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.LLOYDS_NUMBER.getAttribute());
    }

    @Override
    public String getOriginUnloc(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.ORIGIN_UNLOC_CODE.getAttribute());
    }

    @Override
    public String getOriginCountry(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getOriginCityName(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getOriginSubdivision(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getOriginTerminal(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getDestinationUnloc(Map scheduleDataHit) {
        return extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.DESTINATION_UNLOC_CODE.getAttribute());
    }

    @Override
    public String getDestinationCountry(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getDestinationSubdivision(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getDestinationCityName(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getDestinationTerminal(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map scheduleDataHit) {
        String originDepartureDate = extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.ORIGIN_DEPARTURE_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(originDepartureDate, TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(originDepartureDate, TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map scheduleDataHit) {
        String destinationArrivalDate = extractAttributeFromSourceAttribute(scheduleDataHit, InttraScheduleDataResponse.DESTINATION_ARRIVAL_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(destinationArrivalDate, TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(destinationArrivalDate, TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getEstimatedTerminalCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getBkCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getSiCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map scheduleDataHit) {
        return null;
    }

    @Override
    public Integer getTotalDuration(Map scheduleDataHit) {
        return FunctionUtils.calculateScheduleTransitDuration().apply(getOriginDepartureDate(scheduleDataHit), getDestinationArrivalDate(scheduleDataHit));
    }

    @Override
    public String getScheduleType(Map scheduleDataHit) {
        return ScheduleType.UNSPECIFIED.getType();
    }

    @Override
    public List<Map> getTransportLegs(Map scheduleDataHit) {
        return null;
    }

    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new DefaultTransportLegTranslator();
    }

    private String extractAttributeFromSourceAttribute(Map scheduleDataHit, String attribute) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if (null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, attribute)) {
            return sourceAttribute.get(attribute).toString();
        }
        return null;
    }

    private HashMap getSourceAttribute(Map scheduleDataHit) {
        if (FunctionUtils.mapContainsKey(scheduleDataHit, InttraScheduleDataResponse.SOURCE.getAttribute())) {
            return (HashMap) scheduleDataHit.get(InttraScheduleDataResponse.SOURCE.getAttribute());
        }
        return null;
    }
}
