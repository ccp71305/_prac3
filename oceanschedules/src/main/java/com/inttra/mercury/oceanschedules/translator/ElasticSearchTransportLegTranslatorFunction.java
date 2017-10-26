package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.InttraScheduleLegResponse;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * handles data extraction from elastic-search transport leg data
 *
 */
public class ElasticSearchTransportLegTranslatorFunction extends TransportLegTranslatorFunction {

    @Override
    public Integer getSequence(Map leg) {
        Integer sequence = null;
        String intValueAsString = extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.SEQUENCE.getAttribute());
        if (intValueAsString != null) {
            sequence = Integer.parseInt(intValueAsString);
        }
        return sequence;
    }

    @Override
    public String getServiceName(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.SERVICE_NAME.getAttribute());
    }

    @Override
    public String getTransportName(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.VESSEL_NAME.getAttribute());
    }

    @Override
    public String getConveyanceNumber(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.VOYAGE_NUMBER.getAttribute());
    }

    @Override
    public String getTransportId(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.LLOYDS_NUMBER.getAttribute());
    }

    @Override
    public String getDepartureUnloc(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.LOAD_PORT_UNCODE.getAttribute());
    }

    @Override
    public ZonedDateTime getDepartureDate(Map leg) {
        String originDepartureDate = extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.LOAD_DEPARTURE_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(originDepartureDate,
                TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(originDepartureDate,
                    TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public String getArrivalUnloc(Map leg) {
        return extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.DESTINATION_PORT_UNCODE.getAttribute());
    }

    @Override
    public ZonedDateTime getArrivalDate(Map leg) {
        String originDepartureDate = extractAttributeFromSourceAttribute(leg,
                InttraScheduleLegResponse.DESTINATION_ARRIVAL_DATE.getAttribute());
        if (ScheduleSearchHelper.enforceDatePattern(originDepartureDate,
                TimeAttribute.SCHEDULE_DATE_PATTERN)) {
            return FunctionUtils.convertToZonedDateTimeByPattern().apply(originDepartureDate,
                    TimeAttribute.SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    @Override
    public Boolean getTransshipmentIndicator(Map leg) {
        Integer seqquence =   getSequence(leg);
        if (seqquence == null) {
            return null;
        } else if (seqquence.intValue() == 1) {
            return Boolean.FALSE;
        } else {
            return Boolean.TRUE;
        }
    }

    @Override
    public Integer getTransitDuration(Map leg) {
        ZonedDateTime departure = getDepartureDate(leg);
        ZonedDateTime arrival = getArrivalDate(leg);
        if (departure != null && arrival != null) {
            long days = ChronoUnit.DAYS.between(departure, arrival) + 1;
            return Long.valueOf(days).intValue();
        }
        return null;
    }

    private String extractAttributeFromSourceAttribute(Map scheduleLegData, String attribute) {
        if (scheduleLegData.keySet().contains(attribute)) {
            Object value = scheduleLegData.get(attribute);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

}
