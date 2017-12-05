package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import java.util.function.Predicate;

public class PortOfLoadPredicate implements Predicate<RichAllocation> {
    private final Integer portOfLoadLocationId;
    private final boolean matchIfNull;

    public PortOfLoadPredicate(Integer portOfLoadLocationId, boolean matchIfNull) {
        this.portOfLoadLocationId = portOfLoadLocationId;
        this.matchIfNull = matchIfNull;
    }

    @Override
    public boolean test(RichAllocation richAllocation) {
        if (portOfLoadLocationId == null) {
            return matchIfNull;
        }
        final Supply supply = richAllocation.getSupply();
        SupplyBy supplyBy = supply.getDetails().getSupplyBy();
        if (SupplyBy.PORT == supplyBy) {
            return portOfLoadLocationId.equals(supply.getPort().getLocationId());
        } else {
            final Forecast forecast = richAllocation.getForecast();
            return portOfLoadLocationId.equals(forecast.getDetails().getPortOfLoad().getLocationId());
        }
    }
}
