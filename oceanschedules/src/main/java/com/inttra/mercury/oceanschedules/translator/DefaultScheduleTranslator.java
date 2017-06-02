package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.InttraScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 
 *
 */
public class DefaultScheduleTranslator implements ScheduleTranslator<Map> {
    
    public DefaultScheduleTranslator() {
    }

    @Override
    public String getScac(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.CARRIER_ID.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.CARRIER_ID.getAttribute()).toString();
        }
        return null;
    }

    @Override
    public String getCarrierName(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.COMPANY_NAME.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.COMPANY_NAME.getAttribute()).toString();
        }
        return null;
    }

    @Override
    public String getServiceName(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.SERVICE_NAME.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.SERVICE_NAME.getAttribute()).toString();
        }
        return null;
    }

    @Override
    public String getVesselName(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.VESSEL_NAME.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.VESSEL_NAME.getAttribute()).toString();
        }
        return null;
    }

    @Override
    public String getVoyageNumber(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.VOYAGE_NUMBER.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.VOYAGE_NUMBER.getAttribute()).toString();
        }
        return null;
    }

    @Override
    public String getImoNumber(Map scheduleDataHit) {
        return null;
    }

    @Override
    public String getOriginUnloc(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.ORIGIN_UNLOC_CODE.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.ORIGIN_UNLOC_CODE.getAttribute()).toString();
        }
        return null;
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
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.DESTINATION_UNLOC_CODE.getAttribute())) {
            return scheduleDataHit.get(InttraScheduleDataResponse.DESTINATION_UNLOC_CODE.getAttribute()).toString();
        }
        return null;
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
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.ORIGIN_DEPARTURE_DATE.getAttribute())) {
            String originDepartureDate = scheduleDataHit.get(InttraScheduleDataResponse.ORIGIN_DEPARTURE_DATE.getAttribute()).toString();
            return FunctionUtils.convertElasticScheduleDateFormat().apply(originDepartureDate);
        }
        return null;
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map scheduleDataHit) {
        HashMap sourceAttribute = getSourceAttribute(scheduleDataHit);
        if(null != sourceAttribute && FunctionUtils.mapContainsKey(sourceAttribute, InttraScheduleDataResponse.DESTINATION_ARRIVAL_DATE.getAttribute())) {
            String destinationArrivalDate = scheduleDataHit.get(InttraScheduleDataResponse.DESTINATION_ARRIVAL_DATE.getAttribute()).toString();
            return FunctionUtils.convertElasticScheduleDateFormat().apply(destinationArrivalDate);
        }
        return null;
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map scheduleDataHit) {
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
    public int getTotalDuration(Map scheduleDataHit) {
        return FunctionUtils.calculateDuration().apply(getOriginDepartureDate(scheduleDataHit), getDestinationArrivalDate(scheduleDataHit));
    }

    @Override
    public List<Map> getTransportLegs(Map object) {
        return null;
    }
    
    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new DefaultTransportLegTranslator();
    }
    
    private HashMap getSourceAttribute(Map scheduleDataHit) {
        if(FunctionUtils.mapContainsKey(scheduleDataHit, InttraScheduleDataResponse.SOURCE.getAttribute())) {
            return (HashMap) scheduleDataHit.get(InttraScheduleDataResponse.SOURCE.getAttribute());
        }
        return null;
    }
}
