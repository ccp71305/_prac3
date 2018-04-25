package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.List;

@Singleton
public class LightAllocationService {
    private final Store<String, LightAllocation> allocationStore;

    @Inject
    public LightAllocationService(Store<String, LightAllocation> allocationStore) {
        this.allocationStore = allocationStore;
    }

    public List<LightAllocation> getAllocationsBySupply(int globalParticipantId, String supplyId) {
        return allocationStore.query(lightAllocation ->
                lightAllocation.getSupplyId().equals(supplyId)
                        && lightAllocation.getGlobalParticipantId() == globalParticipantId);
    }

    public List<LightAllocation> getAllocationsByForecast(int globalParticipantId, String forecastId) {
        return allocationStore.query(lightAllocation ->
                lightAllocation.getForecastId().equals(forecastId)
                        && lightAllocation.getGlobalParticipantId() == globalParticipantId);
    }
}
