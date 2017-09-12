package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * translator interface to map carrier transport leg data to internal representation
 *
 */
public class TransportLegTranslatorFunction implements
        TranslatorFunction<List<Map<String, Object>>, List<TransportLeg>> {

    /**
     * this method executes the supplied TransportLegTranslator function in the constructor on the
     * list of transport leg data and returns the inttra canonical representation
     *
     * @param transportLegs
     * @return List of TransportLeg objects
     */
    @Override
    public final List<TransportLeg> translate(List<Map<String, Object>> transportLegs) {
        if (null != transportLegs) {
            List<TransportLeg> translatedTransportLegList = new ArrayList<>();
            transportLegs.stream().parallel()
                    .map((Map transportLeg) -> {
                        return extractTransportLegTranslation(transportLeg);
                    }).forEachOrdered((leg) -> {
                translatedTransportLegList.add(leg);
            });
            return translatedTransportLegList;
        }
        return null;
    }

    private TransportLeg extractTransportLegTranslation(Map transportLeg) {
        TransportLeg translatedTransportLeg = new TransportLeg();
        translatedTransportLeg.setSequence(getSequence(transportLeg));
        translatedTransportLeg.setTransportID(getTransportId(transportLeg));
        translatedTransportLeg.setServiceName(getServiceName(transportLeg));
        translatedTransportLeg.setTransportType(
                getTransportType(transportLeg));
        translatedTransportLeg.setTransportName(
                getTransportName(transportLeg));
        translatedTransportLeg.setConveyanceNumber(getConveyanceNumber(
                transportLeg));
        translatedTransportLeg.setDepartureUnloc(getDepartureUnloc(
                transportLeg));
        translatedTransportLeg.setDepartureCityName(getDepartureCityName(
                transportLeg));
        translatedTransportLeg.setDepartureCountry(getDepartureCountry(
                transportLeg));
        translatedTransportLeg.setDepartureSubdivision(
                getDepartureSubdivision(transportLeg));
        translatedTransportLeg.setDepartureTerminal(getDepartureTerminal(
                transportLeg));
        translatedTransportLeg.setDepartureDate(
                getDepartureDate(transportLeg));
        translatedTransportLeg.setArrivalUnloc(getArrivalUnloc(transportLeg));
        translatedTransportLeg.setArrivalCityName(getArrivalCityName(
                transportLeg));
        translatedTransportLeg.setArrivalCountry(getArrivalCountry(
                transportLeg));
        translatedTransportLeg.setArrivalSubdivision(getArrivalSubdivision(
                transportLeg));
        translatedTransportLeg.setArrivalTerminal(getArrivalTerminal(
                transportLeg));
        translatedTransportLeg.setArrivalDate(getArrivalDate(transportLeg));
        translatedTransportLeg.setTransshipmentIndicator(
                getTransshipmentIndicator(transportLeg));
        translatedTransportLeg.setTransitDuration(getTransitDuration(
                transportLeg));
        return translatedTransportLeg;
    }

    public Integer getSequence(Map<String, Object> object) {
        return null;
    }

    public String getTransportId(Map<String, Object> object) {
        return null;
    }

    public String getServiceName(Map<String, Object> object) {
        return null;
    }

    public String getTransportType(Map<String, Object> object) {
        return null;
    }

    public String getTransportName(Map<String, Object> object) {
        return null;
    }

    public String getConveyanceNumber(Map<String, Object> object) {
        return null;
    }

    public String getDepartureUnloc(Map<String, Object> object) {
        return null;
    }

    public String getDepartureCityName(Map<String, Object> object) {
        return null;
    }

    public String getDepartureCountry(Map<String, Object> object) {
        return null;
    }

    public String getDepartureSubdivision(Map<String, Object> object) {
        return null;
    }

    public String getDepartureTerminal(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getDepartureDate(Map<String, Object> object) {
        return null;
    }

    public String getArrivalUnloc(Map<String, Object> object) {
        return null;
    }

    public String getArrivalCityName(Map<String, Object> object) {
        return null;
    }

    public String getArrivalCountry(Map<String, Object> object) {
        return null;
    }

    public String getArrivalSubdivision(Map<String, Object> object) {
        return null;
    }

    public String getArrivalTerminal(Map<String, Object> object) {
        return null;
    }

    public ZonedDateTime getArrivalDate(Map<String, Object> object) {
        return null;
    }

    public Boolean getTransshipmentIndicator(Map<String, Object> object) {
        return false;
    }

    public Integer getTransitDuration(Map<String, Object> object) {
        return null;
    }
}
