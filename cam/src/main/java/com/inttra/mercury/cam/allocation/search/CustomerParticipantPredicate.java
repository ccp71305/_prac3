package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;

import java.util.function.Predicate;

public class CustomerParticipantPredicate implements Predicate<Forecast> {
    private final Integer customerParticipantId;
    private final boolean matchIfNull;

    public CustomerParticipantPredicate(Integer customerParticipantId, boolean matchIfNull) {
        this.customerParticipantId = customerParticipantId;
        this.matchIfNull = matchIfNull;
    }

    @Override
    public boolean test(Forecast forecast) {
        if (customerParticipantId == null) {
            return matchIfNull;
        }
        final ForecastDetails details = forecast.getDetails();
        return customerParticipantId.equals(details.getCustomerParticipantId());
    }
}
