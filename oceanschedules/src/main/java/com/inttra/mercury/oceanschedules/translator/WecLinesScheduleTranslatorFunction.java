package com.inttra.mercury.oceanschedules.translator;

import static com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper.verifyAndParseDate;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.BK_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.CARRIER_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.DESTINATION_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.HAZ_BK_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.IMO_NUMBER;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.LEGS;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_TERMINAL;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.ORIGIN_UNLOC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.REEFER_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SCAC;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SERVICE_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.SI_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.TERMINAL_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.TRANSIT_DURATION;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VESSEL_NAME;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VGM_CUTOFF;
import static com.inttra.mercury.oceanschedules.util.WecLinesScheduleDataResponse.VOYAGE_NUMBER;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.calculateTransitDuration;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.extractListOfMapAttributes;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.extractSingleMapAttribute;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

/**
 * handles data extraction from wec lines schedule data
 *
 */
public class WecLinesScheduleTranslatorFunction extends ScheduleTranslatorFunction {

    @Override
    public String getScac(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, SCAC.getAttribute());
    }

    @Override
    public String getCarrierName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, CARRIER_NAME.getAttribute());
    }

    @Override
    public String getServiceName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, SERVICE_NAME.getAttribute());
    }

    @Override
    public String getVesselName(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, VESSEL_NAME.getAttribute());
    }

    @Override
    public String getVoyageNumber(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, VOYAGE_NUMBER.getAttribute());
    }

    @Override
    public String getImoNumber(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, IMO_NUMBER.getAttribute());
    }

    @Override
    public String getOriginUnloc(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, ORIGIN_UNLOC.getAttribute());
    }

    @Override
    public String getOriginTerminal(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, ORIGIN_TERMINAL.getAttribute());
    }

    @Override
    public String getDestinationUnloc(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, DESTINATION_UNLOC.getAttribute());
    }

    @Override
    public String getDestinationTerminal(Map<String, Object> scheduleData) {
        return extractSingleMapAttribute().apply(scheduleData, DESTINATION_TERMINAL.getAttribute());
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String, Object> scheduleData) {
        String terminalCutoff = extractSingleMapAttribute().apply(scheduleData,
                TERMINAL_CUTOFF.getAttribute());
        return verifyAndParseDate(terminalCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String, Object> scheduleData) {
        String bkCutoff = extractSingleMapAttribute().apply(scheduleData,
                BK_CUTOFF.getAttribute());
        return verifyAndParseDate(bkCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String, Object> scheduleData) {
        String siCutoff = extractSingleMapAttribute().apply(scheduleData,
                SI_CUTOFF.getAttribute());
        return verifyAndParseDate(siCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String, Object> scheduleData) {
        String hazBkCutoff = extractSingleMapAttribute().apply(scheduleData,
                HAZ_BK_CUTOFF.getAttribute());
        return verifyAndParseDate(hazBkCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String, Object> scheduleData) {
        String vgmCutoff = extractSingleMapAttribute().apply(scheduleData,
                VGM_CUTOFF.getAttribute());
        return verifyAndParseDate(vgmCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String, Object> scheduleData) {
        String reeferCutoff = extractSingleMapAttribute().apply(scheduleData,
                REEFER_CUTOFF.getAttribute());
        return verifyAndParseDate(reeferCutoff, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String, Object> scheduleData) {
        String originDepartureDate = extractSingleMapAttribute().apply(scheduleData,
                ORIGIN_DEPARTURE_DATE.getAttribute());
        return verifyAndParseDate(originDepartureDate, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String, Object> scheduleData) {
        String destinationArrivalDate = extractSingleMapAttribute().
                apply(scheduleData, DESTINATION_ARRIVAL_DATE.getAttribute());
        return verifyAndParseDate(destinationArrivalDate, WEC_LINES_SCHEDULE_DATE_PATTERN);
    }

    @Override
    public Integer getTotalDuration(Map scheduleDataHit) {
        String transitDuration = extractSingleMapAttribute().apply(scheduleDataHit, TRANSIT_DURATION.getAttribute());
        if (transitDuration != null) {
            return Integer.parseInt(transitDuration);
        }
        return calculateTransitDuration().apply(getOriginDepartureDate(
                scheduleDataHit), getDestinationArrivalDate(scheduleDataHit));
    }

    @Override
    public String getScheduleType(Map scheduleDataHit) {
        if (scheduleDataHit == null) {
            return null;
        }
        if (getTransportLegs(scheduleDataHit).size() > 0) {
            return ScheduleType.TRANSSHIPMENT.getType();
        }
        return ScheduleType.DIRECT.getType();
    }

    @Override
    public TransportLegTranslatorFunction getTransportLegTranslatorFunction() {
        return new WecLinesTransportLegTranslatorFunction();
    }

    @Override
    public List<Map<String, Object>> getTransportLegs(Map<String, Object> scheduleData) {
        List<Map<String, Object>> transportLegs = extractListOfMapAttributes().apply(
                scheduleData, LEGS.getAttribute());
        return transportLegs;
    }

}
