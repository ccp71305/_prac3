package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.TimeAttribute;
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
        return getValue(scheduleDataHit,"carrierName");
    }

    @Override
    public String getServiceName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"serviceName");
    }

    @Override
    public String getVesselName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"vesselName");
    }

    @Override
    public String getVoyageNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"voyagenNmber");
    }

    @Override
    public String getImoNumber(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"imoNumber");
    }

    @Override
    public String getOriginUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originUnloc");
    }

    @Override
    public String getOriginCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originCountry");
    }

    @Override
    public String getOriginCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originCityName");
    }

    @Override
    public String getOriginSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originSubdivision");
    }

    @Override
    public String getOriginTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"originTerminal");
    }

    @Override
    public String getDestinationUnloc(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationUnloc");
    }

    @Override
    public String getDestinationCountry(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationCountry");
    }

    @Override
    public String getDestinationSubdivision(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationSubdivision");
    }

    @Override
    public String getDestinationCityName(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationCityName");
    }

    @Override
    public String getDestinationTerminal(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"destinationTerminal");
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"originDepartureDate");
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"destinationArrivalDate");
    }

    @Override
    public ZonedDateTime getEstimatedTerminalCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"estimatedTerminalCutoff");
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"terminalCutoff");
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"bkCutoff");
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"sicCtoff");
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"hazBkCutoff");
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"vgmCutoff");
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String,Object> scheduleDataHit) {
        return getDate(scheduleDataHit,"reeferCutoff");
    }

    @Override
    public Integer getTotalDuration(Map<String,Object> scheduleDataHit) {
        String duration = getValue(scheduleDataHit,"totalDuration");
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
        return getValue(scheduleDataHit,"estimatedterminalCutoff");
    }

    public String getScheduleType(Map<String,Object> scheduleDataHit) {
        return getValue(scheduleDataHit,"scheduleType");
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
