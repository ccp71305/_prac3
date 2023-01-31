package com.inttra.mercury.oceanschedules.process.common.model.external.maersk;

import com.inttra.mercury.oceanschedules.process.common.SharedUtil;



public enum TransportType {
    BAR(SharedUtil.BARGE),
    BCO(SharedUtil.BARGE), // Barge - Combined Transport
    DST(SharedUtil.RAILROAD), // Doublestack
    FEF(SharedUtil.FEEDER), // Foreign Feeder
    FEO(SharedUtil.FEEDER), // Maersk Owned Feeder
    MVS(SharedUtil.LINER), // Mother Vessel
    RCO(SharedUtil.RAILROAD), // Railroad - Combined
    RR(SharedUtil.RAILROAD),
    SSH("SSH"), // Equalization
    TRK(SharedUtil.TRUCK),
    VSF(SharedUtil.FEEDER), // VSA Feeder
    VSL(SharedUtil.FEEDER), // USA Feeder
    VSM(SharedUtil.LINER); // VSA Mother VSL

    private final String inttraDescription;

    TransportType(String inttraDescription) {
        this.inttraDescription = inttraDescription;
    }

    public String getInttraDescription() { return this.inttraDescription; }

}
