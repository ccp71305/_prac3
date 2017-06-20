package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from test carrier resource (static data response)
 *
 */
public class TestCarrierTransportLegTranslator implements TransportLegTranslator<Map> {

    @Override
    public int getSequence(Map scheduleDataHit) {
        Object sequence =  scheduleDataHit.get("sequence");
        if (sequence == null) {
            return 0;
        }
        try {
            return Integer.valueOf(sequence.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public String getTransportId(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"transportid");
    }

    @Override
    public String getServiceName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"servicename");
    }

    @Override
    public String getTransportType(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"transporttype");
    }

    @Override
    public String getTranportName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"transportname");
    }

    @Override
    public String getConveyanceNumber(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"conveyancenumber");
    }

    @Override
    public String getDepartureUnloc(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"departureunloc");
    }

    @Override
    public String getDepartureCityName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"departurecityname");
    }

    @Override
    public String getDepartureCountry(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"departurecountry");
    }

    @Override
    public String getDepartureSubdivision(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"departuresubdivision");
    }

    @Override
    public String getDepartureTerminal(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"departureterminal");
    }

    @Override
    public ZonedDateTime getDepartureDate(Map scheduleDataHit) {
        return getDate(scheduleDataHit, "departuredate");
    }

    @Override
    public String getArrivalUnloc(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalunloc");
    }

    @Override
    public String getArrivalCityName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalcityname");
    }

    @Override
    public String getArrivalCountry(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalcountry");
    }

    @Override
    public String getArrivalSubdivision(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalsubdivision");
    }

    @Override
    public String getArrivalTerminal(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"arrivalterminal");
    }

    @Override
    public ZonedDateTime getArrivalDate(Map scheduleDataHit) {
        return getDate(scheduleDataHit, "arrivaldate");
    }

    @Override
    public String getTransshipmentIndicator(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"transshipmentindicator");
    }

    @Override
    public int getTransitDuration(Map scheduleDataHit) {
        Object duration =  scheduleDataHit.get("transitduration");
        if (duration == null) {
            return 0;
        }
        try {
            return Integer.valueOf(duration.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private String getValue(Map scheduleDataHit, String key) {
        Object value = null;
        if (scheduleDataHit.containsKey(key)) {
            value = scheduleDataHit.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

    private ZonedDateTime getDate(Map scheduleDataHit, String key) {
        Object date = getValue(scheduleDataHit,key);
        if (date == null) {
            return null;
        }
        return FunctionUtils.convertElasticScheduleDateFormat().apply(date.toString());
    }

}
