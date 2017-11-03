package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.model.Allocation;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class AllocationService {

    @Inject
    public AllocationService() {
    }


    public Allocation generateAllocation(final String forecastId,
                                          final String supplyId,
                                          final int quantity) {
            return Allocation.builder()
                    .allocationId(UUID.randomUUID().toString())
                    .forecastId(forecastId)
                    .supplyId(supplyId)
                    .quantity(quantity)
                    .build();
    }

    public List<Allocation> createAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        if (!results.contains(allocation)) {
            results.add(allocation);
        }
        return results;
    }

    public List<Allocation> updateAllocation(final List<Allocation> allocations,
                                              final Allocation allocation) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        results.stream()
                .filter(a -> a.equals(allocation))
                .findFirst()
                .ifPresent(a -> a.setQuantity(allocation.getQuantity()));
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
