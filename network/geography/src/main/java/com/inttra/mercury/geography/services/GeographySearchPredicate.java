package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.LocationFunction;

import java.util.List;
import java.util.function.Predicate;

public class GeographySearchPredicate implements Predicate<Geography> {
    private final boolean seaportsOnly;
    private final Continent continent;

    public GeographySearchPredicate(boolean seaportsOnly, Continent continent) {
        this.seaportsOnly = seaportsOnly;
        this.continent = continent;
    }

    @Override
    public boolean test(Geography geography) {
        List<LocationFunction> functions = geography.getFunctions();
        boolean isSeaport = functions != null && functions.stream()
                .map(LocationFunction::getFunctionCode)
                .anyMatch(GeographySearchService.SEAPORT_FUNCTION::equals);
        return (!seaportsOnly || isSeaport) && (continent == null || continent == geography.getContinent());
    }
}
