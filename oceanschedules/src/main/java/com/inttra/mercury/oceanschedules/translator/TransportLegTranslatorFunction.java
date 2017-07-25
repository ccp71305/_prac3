package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * handles translation of transport leg objects based on provided
 * TransportLegTranslator TransportLegTranslator is set based on transport leg
 * data source
 *
 */
public class TransportLegTranslatorFunction implements Function<List<Map>, List<TransportLeg>> {

    private final TransportLegTranslator transportLegTranslator;

    public TransportLegTranslatorFunction(TransportLegTranslator transportLegTranslator) {
        this.transportLegTranslator = transportLegTranslator;
    }

    /**
     * this method executes the supplied TransportLegTranslator function in the
     * constructor on the list of transport leg data and returns the inttra canonical
     * representation
     * 
     * @param transportLegs
     * @return List of TransportLeg objects
     */
    @Override
    public List<TransportLeg> apply(List<Map> transportLegs) {
        if(null != transportLegs) {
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
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setTransportID(transportLegTranslator.getTransportId(transportLeg));
        translatedTransportLeg.setServiceName(transportLegTranslator.getServiceName(transportLeg));
        translatedTransportLeg.setTransportType(transportLegTranslator.getTransportType(transportLeg));
        translatedTransportLeg.setTransportName(transportLegTranslator.getTransportName(transportLeg));
        translatedTransportLeg.setConveyanceNumber(transportLegTranslator.getConveyanceNumber(transportLeg));
        translatedTransportLeg.setDepartureUnloc(transportLegTranslator.getDepartureUnloc(transportLeg));
        translatedTransportLeg.setDepartureCityName(transportLegTranslator.getDepartureCityName(transportLeg));
        translatedTransportLeg.setDepartureCountry(transportLegTranslator.getDepartureCountry(transportLeg));
        translatedTransportLeg.setDepartureSubdivision(transportLegTranslator.getDepartureSubdivision(transportLeg));
        translatedTransportLeg.setDepartureTerminal(transportLegTranslator.getDepartureTerminal(transportLeg));
        translatedTransportLeg.setDepartureDate(transportLegTranslator.getDepartureDate(transportLeg));
        translatedTransportLeg.setArrivalUnloc(transportLegTranslator.getArrivalUnloc(transportLeg));
        translatedTransportLeg.setArrivalCityName(transportLegTranslator.getArrivalCityName(transportLeg));
        translatedTransportLeg.setArrivalCountry(transportLegTranslator.getArrivalCountry(transportLeg));
        translatedTransportLeg.setArrivalSubdivision(transportLegTranslator.getArrivalSubdivision(transportLeg));
        translatedTransportLeg.setArrivalTerminal(transportLegTranslator.getArrivalTerminal(transportLeg));
        translatedTransportLeg.setArrivalDate(transportLegTranslator.getArrivalDate(transportLeg));
        translatedTransportLeg.setTransshipmentIndicator(transportLegTranslator.getTransshipmentIndicator(transportLeg));
        translatedTransportLeg.setTransitDuration(transportLegTranslator.getTransitDuration(transportLeg));
        return translatedTransportLeg;
    }
}
