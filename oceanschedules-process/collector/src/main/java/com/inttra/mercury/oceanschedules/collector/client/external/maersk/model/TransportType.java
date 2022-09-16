package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import static com.inttra.mercury.oceanschedules.collector.util.SharedUtil.BARGE;
import static com.inttra.mercury.oceanschedules.collector.util.SharedUtil.FEEDER;
import static com.inttra.mercury.oceanschedules.collector.util.SharedUtil.LINER;
import static com.inttra.mercury.oceanschedules.collector.util.SharedUtil.RAILROAD;
import static com.inttra.mercury.oceanschedules.collector.util.SharedUtil.TRUCK;

public enum TransportType {
    BAR(BARGE),
    BCO(BARGE), // Barge - Combined Transport
    DST(RAILROAD), // Doublestack
    FEF(FEEDER), // Foreign Feeder
    FEO(FEEDER), // Maersk Owned Feeder
    MVS(LINER), // Mother Vessel
    RCO(RAILROAD), // Railroad - Combined
    RR(RAILROAD),
    SSH("SSH"), // Equalization
    TRK(TRUCK),
    VSF(FEEDER), // VSA Feeder
    VSL(FEEDER), // USA Feeder
    VSM(LINER); // VSA Mother VSL

    private final String inttraDescription;

    TransportType(String inttraDescription) {
        this.inttraDescription = inttraDescription;
    }

    public String getInttraDescription() { return this.inttraDescription; }

}
