package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import java.util.List;
import java.util.function.Predicate;

public class PortOfLoadPredicate implements Predicate<RichAllocation> {
    private final List<String> portOfLoadLocationCodes;
    private final boolean matchIfNull;

    public PortOfLoadPredicate(List<String> portOfLoadLocationCodes, boolean matchIfNull) {
        this.portOfLoadLocationCodes = portOfLoadLocationCodes;
        this.matchIfNull = matchIfNull;
    }

    @Override
    public boolean test(RichAllocation richAllocation) {
        if (portOfLoadLocationCodes == null) {
            return matchIfNull;
        }
        final Supply supply = richAllocation.getSupply();
        SupplyBy supplyBy = supply.getDetails().getSupplyBy();
        if (SupplyBy.PORT == supplyBy) {
            return portOfLoadLocationCodes.stream()
                    .anyMatch(code -> code.equalsIgnoreCase(supply.getPort().getUnlocCode()));
        } else {
            final Forecast forecast = richAllocation.getForecast();
            return portOfLoadLocationCodes.stream()
                    .anyMatch(code -> code.equalsIgnoreCase(forecast.getDetails().getPortOfLoad().getUnlocCode()));
        }
    }
}


