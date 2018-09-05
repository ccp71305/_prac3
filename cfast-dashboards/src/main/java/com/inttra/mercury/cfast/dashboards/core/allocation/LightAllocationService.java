package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.Comparator;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class LightAllocationService {
    private final Store<String, LightAllocation> allocationStore;

    @Inject
    public LightAllocationService(Store<String, LightAllocation> allocationStore) {
        this.allocationStore = allocationStore;
    }

    public List<LightAllocation> getAllocationsBySupply(int globalParticipantId, String supplyId) {
        return allocationStore
                .query(lightAllocation ->
                        lightAllocation.getSupplyId().equals(supplyId)
                                && lightAllocation.getGlobalParticipantId() == globalParticipantId)
                .stream()
                .sorted(Comparator.comparingInt(LightAllocation::getQuantity).reversed())
                .collect(toList());
    }

    public List<LightAllocation> getAllocationsByForecast(int globalParticipantId, String forecastId) {
        return allocationStore
                .query(lightAllocation ->
                        lightAllocation.getForecastId().equals(forecastId)
                                && lightAllocation.getGlobalParticipantId() == globalParticipantId)
                .stream()
                .sorted(Comparator.comparingInt(LightAllocation::getQuantity).reversed())
                .collect(toList());
    }
}
