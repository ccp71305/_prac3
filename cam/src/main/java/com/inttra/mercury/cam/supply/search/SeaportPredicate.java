package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.function.Predicate;

class SeaportPredicate implements Predicate<Supply> {
    private final Integer portLocationId;

    SeaportPredicate(Integer portLocationId) {
        this.portLocationId = portLocationId;
    }

    @Override
    public boolean test(Supply supply) {
        if (portLocationId == null) {
            return true;
        }
        final Seaport port = supply.getPort();
        return port != null && port.getLocationId() == portLocationId;
    }
}
