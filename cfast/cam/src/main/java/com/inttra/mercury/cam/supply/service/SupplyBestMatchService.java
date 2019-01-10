package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.search.SearchResultsSortComparator;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.toList;

@Singleton
public class SupplyBestMatchService {
    private final SupplyService supplyService;
    private final SearchResultsSortComparator sortingComparator;
    private final LocationHelper locationHelper;
    private final SupplyByPreferenceMatcher supplyMatcher;

    @Inject
    public SupplyBestMatchService(SupplyService supplyService,
                                  LocationHelper locationHelper,
                                  SupplyByPreferenceMatcher supplyMatcher,
                                  SearchResultsSortComparator sortingComparator) {
        this.supplyService = supplyService;
        this.locationHelper = locationHelper;
        this.supplyMatcher = supplyMatcher;
        this.sortingComparator = sortingComparator;
    }

    public Map<AllocationPreference, List<Supply>> findMatchingSupplies(TenantContext tenantContext, Forecast forecast) {
        final YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());

        final List<Supply> supplies = supplyService.findRange(tenantContext, yearAndWeek, yearAndWeek);
        final List<Supply> filteredByPortOfLoad = filterByPortOfLoad(forecast, supplies);

        final List<AllocationPreference> allocationPreferences = forecast.getDetails().getAllocationPreferences();

        Map<AllocationPreference, List<Supply>> matchedSupplies = new LinkedHashMap<>();

        allocationPreferences.forEach(allocationPreference -> {
            List<Supply> matchedByPreference = filteredByPortOfLoad.stream()
                    .filter(supply -> supplyMatcher.isMatching(allocationPreference, supply))
                    .sorted(sortingComparator)
                    .collect(toList());

            matchedSupplies.put(allocationPreference, matchedByPreference);
            filteredByPortOfLoad.removeAll(matchedByPreference);
        });

        return matchedSupplies;
    }

    private List<Supply> filterByPortOfLoad(Forecast forecast, List<Supply> filteredByWeek) {
        return filteredByWeek.stream()
                .filter(supply -> {
                    Set<Integer> supplyLocations = locationHelper.getPortOfLoadLocations(supply);
                    Set<Integer> forecastLocations = locationHelper.getPortOfLoadLocations(forecast);
                    return supplyLocations.stream().anyMatch(forecastLocations::contains);
                })
                .collect(toList());
    }

}
