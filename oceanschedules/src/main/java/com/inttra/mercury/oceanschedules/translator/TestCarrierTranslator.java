package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

/**
 * handles data extraction from test carrier resource (static data response)
 *
 */
@Slf4j
public class TestCarrierTranslator implements ScheduleTranslator<Map> {

    public TestCarrierTranslator() {
    }

    @Override
    public String getScac(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"scac");
    }

    @Override
    public String getCarrierName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"carriername");
    }

    @Override
    public String getServiceName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"servicename");
    }

    @Override
    public String getVesselName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"vesselname");
    }

    @Override
    public String getVoyageNumber(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"voyagenumber");
    }

    @Override
    public String getImoNumber(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"imonumber");
    }

    @Override
    public String getOriginUnloc(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"originunloc");
    }

    @Override
    public String getOriginCountry(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"origincountry");
    }

    @Override
    public String getOriginCityName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"origincityname");
    }

    @Override
    public String getOriginSubdivision(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"originsubdivision");
    }

    @Override
    public String getOriginTerminal(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"originterminal");
    }

    @Override
    public String getDestinationUnloc(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationunloc");
    }

    @Override
    public String getDestinationCountry(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationcountry");
    }

    @Override
    public String getDestinationSubdivision(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationsubdivision");
    }

    @Override
    public String getDestinationCityName(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationcityname");
    }

    @Override
    public String getDestinationTerminal(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationterminal");
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"origindeparturedate");
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"destinationarrivaldate");
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"terminalcutoff");
    }

    @Override
    public ZonedDateTime getBkCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"bkcutoff");
    }

    @Override
    public ZonedDateTime getSiCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"sicutoff");
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"hazbkcutoff");
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"vgmcutoff");
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map scheduleDataHit) {
        return getDate(scheduleDataHit,"reefercutoff");
    }

    @Override
    public int getTotalDuration(Map scheduleDataHit) {
        String duration = getValue(scheduleDataHit,"totalduration");
        if (duration == null) {
            return 0;
        }
        try {
            return Integer.valueOf(duration);
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public List<Map> getTransportLegs(Map scheduleDataHit) {
        return (List<Map>)scheduleDataHit.get("legs");
    }

    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new TestCarrierTransportLegTranslator();
    }

    public String getEstimatedTermincalCutoffIndicator(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"estimatedterminalcutoff");
    }

    public String getScheduleType(Map scheduleDataHit) {
        return getValue(scheduleDataHit,"scheduletype");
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
