package com.inttra.mercury.booking.carrierspotrates.mapping;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;

public class CarrierResponseToCanonical {

    public SpotRates map(String scac, Offers carrierResponse){
        switch(scac.toUpperCase()){
            case "MAEU" :
            case "SAFU" :
            MaerskResponseToCanonical maerskResponseToCanonical = new MaerskResponseToCanonical();
            return maerskResponseToCanonical.map(carrierResponse);
            default: throw  new IllegalArgumentException("Carrier scac not found for Mapping : " + scac);
        }
    }
}
