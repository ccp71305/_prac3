package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.forecast.model.Forecast;

import java.util.List;
import java.util.function.Predicate;

public class PortOfDischargePredicate implements Predicate<Forecast> {
    private final List<String> portOfDischargeLocationCodes;
    private final boolean matchIfNull;

    public PortOfDischargePredicate(List<String> portOfDischargeLocationCodes, boolean matchIfNull) {
        this.portOfDischargeLocationCodes = portOfDischargeLocationCodes;
        this.matchIfNull = matchIfNull;
    }

    @Override
    public boolean test(Forecast forecast) {
        if (portOfDischargeLocationCodes == null) {
            return matchIfNull;
        }

        return portOfDischargeLocationCodes.stream()
                .anyMatch(code -> code.equalsIgnoreCase(forecast.getDetails().getPortOfDischarge().getUnlocCode()));
    }
}
