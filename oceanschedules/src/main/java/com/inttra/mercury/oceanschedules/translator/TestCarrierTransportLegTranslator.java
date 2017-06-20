package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from test carrier resource (static data response)
 *
 */
public class TestCarrierTransportLegTranslator implements TransportLegTranslator<Map<String,Object>> {

    @Override
    public int getSequence(Map<String,Object> scheduleDataHit) {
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
        return getValue(scheduleDataHit,"transportid");
    }

    @Override
    public String getServiceName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"servicename");
    }

    @Override
    public String getTransportType(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transporttype");
    }

    @Override
    public String getTranportName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transportname");
    }

    @Override
    public String getConveyanceNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"conveyancenumber");
    }

    @Override
    public String getDepartureUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureunloc");
    }

    @Override
    public String getDepartureCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departurecityname");
    }

    @Override
    public String getDepartureCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departurecountry");
    }

    @Override
    public String getDepartureSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departuresubdivision");
    }

    @Override
    public String getDepartureTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"departureterminal");
    }

    @Override
    public ZonedDateTime getDepartureDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit, "departuredate");
    }

    @Override
    public String getArrivalUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalunloc");
    }

    @Override
    public String getArrivalCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalcityname");
    }

    @Override
    public String getArrivalCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalcountry");
    }

    @Override
    public String getArrivalSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalsubdivision");
    }

    @Override
    public String getArrivalTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalterminal");
    }

    @Override
    public ZonedDateTime getArrivalDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit, "arrivaldate");
    }

    @Override
    public String getTransshipmentIndicator(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"transshipmentindicator");
    }

    @Override
    public int getTransitDuration(Map<String,Object> scheduleDataHit) {
        Object duration =  scheduleDataHit.get("transitduration");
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
        return FunctionUtils.convertElasticScheduleDateFormat().apply(date.toString());
    }

}
