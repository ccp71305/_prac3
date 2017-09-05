package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from test carrier resource (static data response)
 *
 */
public class TestCarrierTransportLegTranslator implements TransportLegTranslator<Map<String,Object>> {

    @Override
    public Integer getSequence(Map<String,Object> scheduleDataHit) {
        Object sequence =  scheduleDataHit.get("sequence");
        if (sequence == null) {
            return 0;
        }
        try {
            return Integer.valueOf(sequence.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public String getTransportId(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transportId");
    }

    @Override
    public String getServiceName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"serviceName");
    }

    @Override
    public String getTransportType(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transportType");
    }

    @Override
    public String getTransportName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transportName");
    }

    @Override
    public String getConveyanceNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"conveyanceNumber");
    }

    @Override
    public String getDepartureUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureUnloc");
    }

    @Override
    public String getDepartureCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureCityName");
    }

    @Override
    public String getDepartureCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureCountry");
    }

    @Override
    public String getDepartureSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureSubdivision");
    }

    @Override
    public String getDepartureTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureTerminal");
    }

    @Override
    public ZonedDateTime getDepartureDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit, "departureDate");
    }

    @Override
    public String getArrivalUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalUnloc");
    }

    @Override
    public String getArrivalCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalCityName");
    }

    @Override
    public String getArrivalCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalCountry");
    }

    @Override
    public String getArrivalSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalSubdivision");
    }

    @Override
    public String getArrivalTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalTerminal");
    }

    @Override
    public ZonedDateTime getArrivalDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit, "arrivalDate");
    }

    @Override
    public String getTransshipmentIndicator(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transshipmentIndicator");
    }

    @Override
    public Integer getTransitDuration(Map<String,Object> scheduleDataHit) {
        Object duration =  scheduleDataHit.get("transitDuration");
        if (duration == null) {
            return 0;
        }
        try {
            return Integer.valueOf(duration.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String getValue(Map<String,Object> scheduleDataHit, String key) {
        Object value = null;
        if (scheduleDataHit.containsKey(key)) {
            value = scheduleDataHit.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

    private ZonedDateTime getDate(Map<String,Object> scheduleDataHit, String key) {
        Object date = getValue(scheduleDataHit,key);
        if (date == null) {
            return null;
        }
        return FunctionUtils.convertToZonedDateTimeByPattern().apply(date.toString(), TimeAttribute.SCHEDULE_DATE_PATTERN);
    }

}
