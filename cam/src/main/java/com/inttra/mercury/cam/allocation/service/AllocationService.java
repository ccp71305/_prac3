package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.http.HttpMethod;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class AllocationService {

    private SupplyService supplyService;

    private ForecastService forecastService;

    @Inject
    public AllocationService(ForecastService forecastService,
                             SupplyService supplyService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }

    public List<Allocation> changeAllocations(final HttpMethod httpMethod,
                                              final String forecastId,
                                              final String supplyId,
                                              final int quantity,
                                              final User user) {
        final int inttraCompanyId = user.getCompanyId();
        final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, supplyId);
        final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, forecastId);

        optionalSupply.orElseThrow(NotFoundException::new);
        optionalForecast.orElseThrow(NotFoundException::new);

        final Forecast forecast = optionalForecast.get();
        final Supply supply = optionalSupply.get();

        final Allocation allocation = generateAllocation(forecast, supply, quantity);

        if (HttpMethod.POST == httpMethod) {
            supply.setAllocations(createAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(createAllocation(forecast.getAllocations(), allocation));
        } else if (HttpMethod.PUT == httpMethod) {
            supply.setAllocations(updateAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(updateAllocation(forecast.getAllocations(), allocation));
        } else if (HttpMethod.DELETE == httpMethod) {
            supply.setAllocations(deleteAllocation(supply.getAllocations(), allocation));
            forecast.setAllocations(deleteAllocation(forecast.getAllocations(), allocation));
        }

        forecastService.save(user, forecast);
        supplyService.save(user, supply);

        return supply.getAllocations();
    }

    private Allocation generateAllocation(final Forecast forecast,
                                          final Supply supply,
                                          final int quantity) {
        return Allocation.builder()
                    .allocationId(UUID.randomUUID().toString())
                    .forecastId(forecast.getUniqueId())
                    .supplyId(supply.getUniqueId())
                    .quantity(quantity)
                    .build();
    }

    private List<Allocation> createAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        if (!results.contains(allocation)) {
            results.add(allocation);
        }
        return results;
    }

    private List<Allocation> updateAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst()
                .ifPresent(a -> a.setQuantity(allocation.getQuantity()));
        return results;
    }

    private List<Allocation> deleteAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        return results.stream()
                .filter(a -> !a.equals(allocation))
                .collect(Collectors.toList());
    }

}
