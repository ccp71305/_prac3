package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleResponseAttribute;
import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleResponseData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from hamburg sud transport leg data
 */

public class HamburgSudTransportLegTranslatorFunction extends
        TransportLegTranslatorFunction {

    @Override
    public String getTransportId(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.VESSEL.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes,
                HamburgSudScheduleResponseAttribute.IMO_NUMBER.getAttribute());
    }

    @Override
    public String getTransportType(Map<String, Object> leg) {
        return FunctionUtils.extractSingleMapAttribute().apply(leg,
                HamburgSudScheduleResponseAttribute.TRANSPORT_MODE.getAttribute());
    }

    @Override
    public String getTransportName(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.VESSEL.getAttribute());
        String vesselName = FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes,
                HamburgSudScheduleResponseAttribute.NAME.getAttribute());
        if (vesselName == null || vesselName.isEmpty()) {
            String transportMode = getTransportType(leg);
            if (HamburgSudScheduleResponseData.TRANSPORT_MODE_FEEDER.getAttribute().equals(transportMode)) {
                vesselName = HamburgSudScheduleResponseData.TRANSPORT_NAME_FEEDER.getAttribute();
            }
        }
        return vesselName;
    }

    @Override
    public String getConveyanceNumber(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.VESSEL.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes,
                HamburgSudScheduleResponseAttribute.VOYAGE.getAttribute());
    }

    @Override
    public String getDepartureUnloc(Map<String, Object> leg) {
        Map<String, Object> fromAttributes = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.FROM.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(fromAttributes,
                HamburgSudScheduleResponseAttribute.UNLOCODE.getAttribute());
    }

    @Override
    public String getDepartureTerminal(Map<String, Object> leg) {
        Map<String, Object> fromAttribute = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.FROM.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(fromAttribute,
                HamburgSudScheduleResponseAttribute.FACILITY_NAME.getAttribute());
    }

    @Override
    public ZonedDateTime getDepartureDate(Map<String, Object> leg) {
        String expectedDeparture = FunctionUtils.extractSingleMapAttribute().apply(leg,
                HamburgSudScheduleResponseAttribute.EXPECTED_DEPARTURE_IN_UTC.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(expectedDeparture,
                TimeAttribute.HAMBURG_SUD_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(expectedDeparture,
                    TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public String getArrivalUnloc(Map<String, Object> leg) {
        Map<String, Object> toAttributes = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.TO.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(toAttributes,
                HamburgSudScheduleResponseAttribute.UNLOCODE.getAttribute());
    }

    @Override
    public String getArrivalTerminal(Map<String, Object> leg) {
        Map<String, Object> toAttribute = FunctionUtils.extractMapAttributes().apply(leg,
                HamburgSudScheduleResponseAttribute.TO.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(toAttribute,
                HamburgSudScheduleResponseAttribute.FACILITY_NAME.getAttribute());
    }

    @Override
    public ZonedDateTime getArrivalDate(Map<String, Object> leg) {
        String expectedArrival = FunctionUtils.extractSingleMapAttribute().apply(leg,
                HamburgSudScheduleResponseAttribute.EXPECTED_ARRIVAL_IN_UTC.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(expectedArrival,
                TimeAttribute.HAMBURG_SUD_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(expectedArrival,
                    TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public String getTransshipmentIndicator(Map<String, Object> leg) {
        return FunctionUtils.extractSingleMapAttribute().apply(leg,
                HamburgSudScheduleResponseAttribute.IS_TRANSSHIPMENT.getAttribute());
    }

    @Override
    public Integer getTransitDuration(Map<String, Object> leg) {
        String duration = FunctionUtils.extractSingleMapAttribute().apply(leg,
                HamburgSudScheduleResponseAttribute.DURATION_IN_DAYS.getAttribute());
        if (duration != null) {
            return Integer.parseInt(duration);
        }
        return null;
    }
}
