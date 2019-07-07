package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper.verifyAndParseDate;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.ARRIVAL_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.ARRIVAL_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.CONVEYANCE_NUMBER;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.DEPARTURE_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.DEPARTURE_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.SEQUENCE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.SERVICE_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.TRANSIT_DURATION;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.TRANSPORT_ID;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.TRANSPORT_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.TRANSPORT_TYPE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleLegResponse.TRANSSHIPMENT_INDICATOR;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.extractSingleMapAttribute;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

/**
 * handles data extraction from wec lines transport leg data
 *
 */
public class WecLinesTransportLegTranslatorFunction extends TransportLegTranslatorFunction {

    @Override
    public Integer getSequence(Map<String, Object> legData) {
        String sequence = SEQUENCE.getAttribute();
        if (mapContainsKey(legData, sequence)) {
            return Integer.parseInt(legData.get(sequence).toString());
        }
        return null;
    }

    @Override
    public String getTransportId(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, TRANSPORT_ID.getAttribute());
    }

    @Override
    public String getServiceName(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, SERVICE_NAME.getAttribute());
    }

    @Override
    public String getTransportType(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, TRANSPORT_TYPE.getAttribute());
    }

    @Override
    public String getTransportName(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, TRANSPORT_NAME.getAttribute());
    }

    @Override
    public String getConveyanceNumber(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, CONVEYANCE_NUMBER.getAttribute());
    }

    @Override
    public String getDepartureUnloc(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, DEPARTURE_UNLOC.getAttribute());
    }

    @Override
    public String getDepartureTerminal(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, DEPARTURE_TERMINAL.getAttribute());
    }

    @Override
    public ZonedDateTime getDepartureDate(Map<String, Object> legData) {
        String departureDate = extractSingleMapAttribute().apply(legData,
                DEPARTURE_DATE.getAttribute());
        return verifyAndParseDate(departureDate, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public String getArrivalUnloc(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, ARRIVAL_UNLOC.getAttribute());
    }

    @Override
    public String getArrivalTerminal(Map<String, Object> legData) {
        return extractSingleMapAttribute().apply(legData, ARRIVAL_TERMINAL.getAttribute());
    }

    @Override
    public ZonedDateTime getArrivalDate(Map<String, Object> legData) {
        String arrivalDate = extractSingleMapAttribute().apply(legData,
                ARRIVAL_DATE.getAttribute());
        return verifyAndParseDate(arrivalDate, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public Boolean getTransshipmentIndicator(Map<String, Object> legData) {
        String transshipmentIndicator = TRANSSHIPMENT_INDICATOR.getAttribute();
        if (mapContainsKey(legData, transshipmentIndicator)) {
            return Boolean.parseBoolean(legData.get(transshipmentIndicator).toString());
        }
        return false;
    }

    @Override
    public Integer getTransitDuration(Map<String, Object> legData) {
        String duration = TRANSIT_DURATION.getAttribute();
        if (mapContainsKey(legData, duration)) {
            return Integer.parseInt(legData.get(duration).toString());
        }
        return null;
    }
}
