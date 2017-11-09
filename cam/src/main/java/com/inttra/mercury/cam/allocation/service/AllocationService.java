package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.*;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class AllocationService {

    private SupplyService supplyService;

    private ForecastService forecastService;

    @Inject
    public AllocationService(SupplyService supplyService,
                             ForecastService forecastService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }


    public List<Allocation> updateAllocationsQuantity(final String forecastId,
                                                      final String supplyId,
                                                      final int quantity,
                                                      final User user) {
        final int inttraCompanyId = user.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
        final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
        final Allocation allocation = this.generateAllocation(forecastId, supplyId, quantity);
        final Set<Allocation> allocationsResult = new HashSet<>();

        if (!optionalForecast.isPresent() || !optionalSupply.isPresent()) {
            throw new ForecastSupplyNotFoundException(forecastId, supplyId);
        }
        final Forecast forecast = optionalForecast.get();
        final Supply supply = optionalSupply.get();

        if (quantity > 0) {
            supply.setAllocations(this.updateAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(this.updateAllocation(forecast.getAllocations(), allocation));
        } else if (quantity == 0) {
            supply.setAllocations(this.deleteAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(this.deleteAllocation(forecast.getAllocations(), allocation));
        }

        // TODO : transaction required
        supplyService.save(user, supply);
        forecastService.save(user, forecast);

        // Add into the set to remove duplicates allocation that exist in both supply and forecast
        allocationsResult.addAll(forecast.getAllocations());
        allocationsResult.addAll(forecast.getAllocations());

        return new ArrayList<>(allocationsResult);
    }


    private Allocation generateAllocation(final String forecastId,
                                          final String supplyId,
                                          final int quantity) {
            return Allocation.builder()
                    .allocationId(UUID.randomUUID().toString())
                    .forecastId(forecastId)
                    .supplyId(supplyId)
                    .quantity(quantity)
                    .build();
    }

    public List<Allocation> updateAllocation(final List<Allocation> allocations,
                                             final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        final Optional<Allocation> optionalAllocation = results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst();
        optionalAllocation.ifPresent(a -> a.setQuantity(allocation.getQuantity()));
        if (!optionalAllocation.isPresent()) {
            results.add(allocation);
        }
        return results;
    }

    public List<Allocation> deleteAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        return results.stream()
                .filter(a -> !a.equals(allocation))
                .collect(Collectors.toList());
    }

}
