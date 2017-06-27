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
public class TestCarrierTranslator implements ScheduleTranslator<Map<String,Object>> {

    public TestCarrierTranslator() {
    }

    @Override
    public String getScac(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"scac");
    }

    @Override
    public String getCarrierName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"carriername");
    }

    @Override
    public String getServiceName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"servicename");
    }

    @Override
    public String getVesselName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"vesselname");
    }

    @Override
    public String getVoyageNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"voyagenumber");
    }

    @Override
    public String getImoNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"imonumber");
    }

    @Override
    public String getOriginUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originunloc");
    }

    @Override
    public String getOriginCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"origincountry");
    }

    @Override
    public String getOriginCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"origincityname");
    }

    @Override
    public String getOriginSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originsubdivision");
    }

    @Override
    public String getOriginTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originterminal");
    }

    @Override
    public String getDestinationUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationunloc");
    }

    @Override
    public String getDestinationCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationcountry");
    }

    @Override
    public String getDestinationSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationsubdivision");
    }

    @Override
    public String getDestinationCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationcityname");
    }

    @Override
    public String getDestinationTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationterminal");
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"origindeparturedate");
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"destinationarrivaldate");
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"terminalcutoff");
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"bkcutoff");
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"sicutoff");
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"hazbkcutoff");
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"vgmcutoff");
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"reefercutoff");
    }

    @Override
    public Integer getTotalDuration(Map<String,Object> scheduleDataHit) {
        String duration = getValue(scheduleDataHit,"totalduration");
        if (duration == null) {
            return null;
        }
        try {
            return Integer.valueOf(duration);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public List<Map<String,Object>> getTransportLegs(Map<String,Object> scheduleDataHit) {
        return (List<Map<String,Object>>)scheduleDataHit.get("legs");
    }

    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new TestCarrierTransportLegTranslator();
    }

    public String getEstimatedTermincalCutoffIndicator(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"estimatedterminalcutoff");
    }

    public String getScheduleType(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"scheduletype");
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
