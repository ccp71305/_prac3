package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.forecast.model.Forecast;

import java.util.List;
import java.util.function.Predicate;

public final class ForecastWithAllocationsPredicate implements Predicate<Forecast> {
    @Override
    public boolean test(Forecast forecast) {
        final List<Allocation> allocations = forecast.getAllocations();
        return allocations != null && !allocations.isEmpty();
    }
}
