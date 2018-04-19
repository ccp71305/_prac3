package com.inttra.mercury.cfast.dashboards.customer.predicate;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import lombok.AllArgsConstructor;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.apache.commons.lang.StringUtils.isBlank;

@AllArgsConstructor
public class ForecastPredicate implements Predicate<ForecastAggregate> {

    private final Integer yearWeekFrom;
    private final Integer yearWeekUntil;
    private final String tradeLane;
    private final Integer portOfLoad;
    private final Integer portOfDischarge;
    private final Set<String> customerKeys;

    @Override
    public boolean test(ForecastAggregate forecastAggregate) {
        ForecastAggregateKey key = forecastAggregate.getKey();
        return filterBy(yearWeekFrom, (expected) -> expected <= key.getYearAndWeek())
                && filterBy(yearWeekUntil, (expected) -> expected >= key.getYearAndWeek())
                && filterBy(tradeLane, (expected) -> expected.equals(key.getTradeLane()))
                && filterBy(portOfLoad, (expected) -> expected.equals(key.getPortOfLoadId()))
                && filterBy(portOfDischarge, (expected) -> expected.equals(key.getPortOfDischargeId()))
                && filterBy(customerKeys, (expected) -> expected.contains(key.getCustomerId()));
    }

    private <T> boolean filterBy(T expected, Function<T, Boolean> condition) {
        return expected == null || condition.apply(expected);
    }

    private boolean filterBy(String expected, Function<String, Boolean> condition) {
        return isBlank(expected) || condition.apply(expected);
    }

    private boolean filterBy(Collection<?> expected, Function<Collection<?>, Boolean> condition) {
        return expected.isEmpty() || condition.apply(expected);
    }
}
