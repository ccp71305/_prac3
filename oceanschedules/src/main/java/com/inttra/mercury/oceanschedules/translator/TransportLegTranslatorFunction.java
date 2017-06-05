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

    @Override
    public List<TransportLeg> apply(List<Map> transportLegs) {
        List<TransportLeg> translatedTransportLegList = new ArrayList<>();
        transportLegs.stream().parallel()
                .map((Map transportLeg) -> {
                    return extractTransportLegTranslation(transportLeg);
                }).forEachOrdered((leg) -> {
            translatedTransportLegList.add(leg);
        });
        return translatedTransportLegList;
    }

    private TransportLeg extractTransportLegTranslation(Map transportLeg) {
        TransportLeg translatedTransportLeg = new TransportLeg();
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getTransportId(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        translatedTransportLeg.setSequence(transportLegTranslator.getSequence(transportLeg));
        return translatedTransportLeg;
    }
}
