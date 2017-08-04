package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from hamburg sud transport leg data
 *
 */
public class HamburgSudTransportLegTranslator implements TransportLegTranslator<Map<String, Object>> {

    @Override
    public Integer getSequence(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getTransportId(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.VESSEL.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes, HamburgSudScheduleDataResponse.IMO_NUMBER.getAttribute());
    }

    @Override
    public String getServiceName(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getTransportType(Map<String, Object> leg) {
        return FunctionUtils.extractSingleMapAttribute().apply(leg, HamburgSudScheduleDataResponse.TRANSPORT_MODE.getAttribute());
    }

    @Override
    public String getTransportName(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.VESSEL.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes, HamburgSudScheduleDataResponse.NAME.getAttribute());
    }

    @Override
    public String getConveyanceNumber(Map<String, Object> leg) {
        Map<String, Object> vesselAttributes = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.VESSEL.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(vesselAttributes, HamburgSudScheduleDataResponse.VOYAGE.getAttribute());
    }

    @Override
    public String getDepartureUnloc(Map<String, Object> leg) {
        Map<String, Object> fromAttributes = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.FROM.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(fromAttributes, HamburgSudScheduleDataResponse.UNLOCODE.getAttribute());
    }

    @Override
    public String getDepartureCityName(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getDepartureCountry(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getDepartureSubdivision(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getDepartureTerminal(Map<String, Object> leg) {
        Map<String, Object> fromAttribute = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.FROM.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(fromAttribute, HamburgSudScheduleDataResponse.FACILITY_NAME.getAttribute());
    }

    @Override
    public ZonedDateTime getDepartureDate(Map<String, Object> leg) {
        String expectedDeparture = FunctionUtils.extractSingleMapAttribute().apply(leg, HamburgSudScheduleDataResponse.EXPECTED_DEPARTURE_IN_UTC.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(expectedDeparture, TimeAttribute.HAMBURG_SUD_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(expectedDeparture, TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public String getArrivalUnloc(Map<String, Object> leg) {
        Map<String, Object> toAttributes = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.TO.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(toAttributes, HamburgSudScheduleDataResponse.UNLOCODE.getAttribute());
    }

    @Override
    public String getArrivalCityName(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getArrivalCountry(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getArrivalSubdivision(Map<String, Object> leg) {
        return null;
    }

    @Override
    public String getArrivalTerminal(Map<String, Object> leg) {
        Map<String, Object> toAttribute = FunctionUtils.extractMapAttributes().apply(leg, HamburgSudScheduleDataResponse.TO.getAttribute());
        return FunctionUtils.extractSingleMapAttribute().apply(toAttribute, HamburgSudScheduleDataResponse.FACILITY_NAME.getAttribute());
    }

    @Override
    public ZonedDateTime getArrivalDate(Map<String, Object> leg) {
        String expectedArrival = FunctionUtils.extractSingleMapAttribute().apply(leg, HamburgSudScheduleDataResponse.EXPECTED_ARRIVAL_IN_UTC.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(expectedArrival, TimeAttribute.HAMBURG_SUD_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(expectedArrival, TimeAttribute.HAMBURG_SUD_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public String getTransshipmentIndicator(Map<String, Object> leg) {
        return FunctionUtils.extractSingleMapAttribute().apply(leg, HamburgSudScheduleDataResponse.IS_TRANSSHIPMENT.getAttribute());
    }

    @Override
    public Integer getTransitDuration(Map<String, Object> leg) {
        String duration = FunctionUtils.extractSingleMapAttribute().apply(leg, HamburgSudScheduleDataResponse.DURATION_IN_DAYS.getAttribute());
        if(duration != null) {
            return Integer.parseInt(duration);
        }
        return null;
    }
}
