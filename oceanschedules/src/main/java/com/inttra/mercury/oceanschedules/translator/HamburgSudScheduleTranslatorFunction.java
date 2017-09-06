package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleResponseAttribute;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.extern.slf4j.Slf4j;

/**
 * handles data extraction from hamburg sud schedule data
 */
@Slf4j
public class HamburgSudScheduleTranslatorFunction extends ScheduleTranslatorFunction {

    /**
     * The scac list in the response is expected to only have a single value because we are
     * requesting a particular carrier's schedule data
     *
     * @param pointToPoint
     * @return
     */
    @Override
    public String getScac(Map<String, Object> pointToPoint) {
        Map<String, Object> products = FunctionUtils.extractMapAttributes().apply(pointToPoint,
                HamburgSudScheduleResponseAttribute.PRODUCTS.getAttribute());
        Set<String> scacSet = FunctionUtils.extractSetOfSingleAttributes().apply(products,
                HamburgSudScheduleResponseAttribute.SCAC.getAttribute());
        if (scacSet != null && scacSet.size() > 0) {
            return scacSet.iterator().next();
        } else {
            return null;
        }
    }

    @Override
    public Integer getTotalDuration(Map<String, Object> pointToPoint) {
        Map<String, Object> routingAttributes = FunctionUtils.extractMapAttributes().apply(
                pointToPoint, HamburgSudScheduleResponseAttribute.ROUTING.getAttribute());
        String commercialTransitTime = FunctionUtils.extractSingleMapAttribute().apply(
                routingAttributes, HamburgSudScheduleResponseAttribute.COMMERCIAL_TRANSIT_TIME.
                        getAttribute());
        if (commercialTransitTime != null) {
            return Integer.parseInt(commercialTransitTime);
        }
        return null;
    }

    @Override
    public String getScheduleType(Map<String, Object> pointToPoint) {
        List<Map<String, Object>> linerTypeTransportLegs = getTransportLegs(pointToPoint);
        boolean hasTransshipment = linerTypeTransportLegs.stream().anyMatch((
                Map<String, Object> linerTypeTransportLeg) -> {
            String isTransshipmentString = FunctionUtils.extractSingleMapAttribute().apply(
                    linerTypeTransportLeg, HamburgSudScheduleResponseAttribute.IS_TRANSSHIPMENT.
                            getAttribute());
            boolean isTransshipment = Boolean.parseBoolean(isTransshipmentString);
            return isTransshipment;
        });
        if (hasTransshipment) {
            return ScheduleType.TRANSSHIPMENT.getType();
        }
        return ScheduleType.DIRECT.getType();
    }

    /**
     * This method filters and returns only legs marked with "Transport Mode" = "Liner"
     *
     * @param pointToPoint
     * @return
     */
    @Override
    public List<Map<String, Object>> getTransportLegs(Map<String, Object> pointToPoint) {
        List<Map<String, Object>> transportLegs = FunctionUtils.extractListOfMapAttributes().apply(
                pointToPoint, HamburgSudScheduleResponseAttribute.LEG.getAttribute());
        return transportLegs;
    }

    @Override
    public TransportLegTranslatorFunction getTransportLegTranslatorFunction() {
        return new HamburgSudTransportLegTranslatorFunction();
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String, Object> pointToPoint) {
        List<Map<String, Object>> transportLegs = getTransportLegs(pointToPoint);
        if (transportLegs != null) {
            Map<String, Object> transportLeg = transportLegs.get(0);
            String cargoCutOffInUtc = FunctionUtils.extractSingleMapAttribute().apply(
                    transportLeg, HamburgSudScheduleResponseAttribute.CARGO_CUTOFF_IN_UTC.getAttribute());
            if (cargoCutOffInUtc != null) {
                ZonedDateTime terminalCutOff = ZonedDateTime.parse(cargoCutOffInUtc, DateTimeFormatter.ISO_DATE_TIME);
                return terminalCutOff;
            }
        }
        return null;
    }
}
