package com.inttra.mercury.cam.allocation.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;

@Singleton
public class AllocationEnricher {
    private final AllocationDao allocationDao;

    @Inject
    public AllocationEnricher(AllocationDao allocationDao) {
        this.allocationDao = allocationDao;
    }

    public void enrichOne(Forecast forecast) {
        List<Allocation> allocationsByForecastId = allocationDao.findAllocationsByForecastId(forecast.getUniqueId());
        forecast.setAllocations(allocationsByForecastId);
    }

    public void enrichOne(Supply supply) {
        List<Allocation> allocationsByForecastId = allocationDao.findAllocationsBySupplyId(supply.getUniqueId());
        supply.setAllocations(allocationsByForecastId);
    }

    public List<Forecast> enrichForecasts(List<Forecast> forecasts) {
        Optional<Integer> globalParticipantId = forecasts.stream()
                .map(Forecast::getGlobalParticipantId)
                .findFirst();
        OptionalInt from = forecasts.stream().mapToInt(Forecast::getYearAndWeek).min();
        OptionalInt to = forecasts.stream().mapToInt(Forecast::getYearAndWeek).max();
        if (globalParticipantId.isPresent() && from.isPresent() && to.isPresent()) {
            List<Allocation> allocations = allocationDao.findAllocations(globalParticipantId.get(),
                    YearAndWeek.valueOf(from.getAsInt()), YearAndWeek.valueOf(to.getAsInt()));
            enrichForecastWithAllocations(forecasts, allocations);
        }
        return forecasts;
    }


    public List<Supply> enrichSupplies(List<Supply> supplies) {
        Optional<Integer> globalParticipantId = supplies.stream()
                .map(Supply::getGlobalParticipantId)
                .findFirst();
        OptionalInt from = supplies.stream().mapToInt(Supply::getYearAndWeek).min();
        OptionalInt to = supplies.stream().mapToInt(Supply::getYearAndWeek).max();
        if (globalParticipantId.isPresent() && from.isPresent() && to.isPresent()) {
            List<Allocation> allocations = allocationDao.findAllocations(globalParticipantId.get(),
                    YearAndWeek.valueOf(from.getAsInt()), YearAndWeek.valueOf(to.getAsInt()));
            enrichSupplyWithAllocations(supplies, allocations);
        }
        return supplies;
    }


    public void enrichForecastWithAllocations(final List<Forecast> forecasts,
                                               final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = this.groupByForecastId(allocations);
        forecasts.stream()
                .filter(forecast -> forecast.getDistinguishedName().startsWith(TypedEntity.MAIN_ENTITY_TYPE))
                .forEach(forecast -> {
                    if (groupedAllocations.containsKey(forecast.getUniqueId())) {
                        forecast.setAllocations(groupedAllocations.get(forecast.getUniqueId()));
                    }
                });
    }


    private Map<String, List<Allocation>> groupByForecastId(final List<Allocation> allocations) {
        return allocations.stream()
                .collect(Collectors.groupingBy(Allocation::getForecastId, Collectors.toList()));
    }


    private void enrichSupplyWithAllocations(final List<Supply> supplies,
                                             final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = groupBySupplyId(allocations);
        supplies.forEach(supply -> {
            if (groupedAllocations.containsKey(supply.getUniqueId())) {
                supply.setAllocations(groupedAllocations.get(supply.getUniqueId()));
            }
        });
    }

    private Map<String, List<Allocation>> groupBySupplyId(final List<Allocation> allocations) {
        return allocations.stream()
                .collect(Collectors.groupingBy(Allocation::getSupplyId, Collectors.toList()));
    }
}
