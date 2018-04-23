package com.inttra.mercury.cfast.dashboards.customer.predicate;

import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;

import java.util.function.Predicate;

public class CompleteForecastPredicate implements Predicate<LightForecast> {
    @Override
    public boolean test(LightForecast forecast) {
        return forecast.getGlobalParticipantId() != 0
                && forecast.getCustomerKey() != null
                && forecast.getYearAndWeek() != 0;
    }
}