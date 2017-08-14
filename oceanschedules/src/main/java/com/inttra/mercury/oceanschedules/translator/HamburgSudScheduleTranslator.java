package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * handles data extraction from hamburg sud schedule data
 *
 */
@Slf4j
public class HamburgSudScheduleTranslator implements ScheduleTranslator<Map<String, Object>> {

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
                HamburgSudScheduleDataResponse.PRODUCTS.getAttribute());
        Set<String> scacSet = FunctionUtils.extractSetOfSingleAttributes().apply(products,
                HamburgSudScheduleDataResponse.SCAC.getAttribute());
        if (scacSet != null && !scacSet.isEmpty()) {
            return scacSet.iterator().next();
        } else {
            return null;
        }
    }

    @Override
    public String getCarrierName(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getServiceName(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getVesselName(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getVoyageNumber(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getImoNumber(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getOriginUnloc(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getOriginCountry(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getOriginCityName(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getOriginSubdivision(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getOriginTerminal(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getDestinationUnloc(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getDestinationCountry(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getDestinationSubdivision(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getDestinationCityName(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public String getDestinationTerminal(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getEstimatedTerminalCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String, Object> pointToPoint) {
        return null;
    }

    @Override
    public Integer getTotalDuration(Map<String, Object> pointToPoint) {
        Map<String, Object> routingAttributes = FunctionUtils.extractMapAttributes().apply(
                pointToPoint, HamburgSudScheduleDataResponse.ROUTING.getAttribute());
        String commercialTransitTime = FunctionUtils.extractSingleMapAttribute().apply(
                routingAttributes, HamburgSudScheduleDataResponse.COMMERCIAL_TRANSIT_TIME.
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
                    linerTypeTransportLeg, HamburgSudScheduleDataResponse.IS_TRANSSHIPMENT.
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
                pointToPoint, HamburgSudScheduleDataResponse.LEG.getAttribute());
        Iterator transportLegsIterator = transportLegs.iterator();
        while (transportLegsIterator.hasNext()) {
            Map<String, Object> transportLeg = (Map<String, Object>) transportLegsIterator.next();
            String transportMode = FunctionUtils.extractSingleMapAttribute().apply(transportLeg,
                    HamburgSudScheduleDataResponse.TRANSPORT_MODE.getAttribute());
            if (!HamburgSudScheduleDataResponse.TRANSPORT_MODE_LINER.getAttribute().equals(
                    transportMode)) {
                transportLegsIterator.remove();
            }
        }
        return transportLegs;
    }

    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new HamburgSudTransportLegTranslator();
    }
}
