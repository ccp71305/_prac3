package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Allocation;

import java.util.function.Function;

@Singleton
public class AllocationToLightAllocationConverter implements Function<Allocation, LightAllocation> {
    @Override
    public LightAllocation apply(Allocation allocation) {
        return LightAllocation.builder()
                .allocationId(allocation.getAllocationId())
                .forecastId(allocation.getForecastId())
                .supplyId(allocation.getSupplyId())
                .globalParticipantId(allocation.getGlobalParticipantId())
                .lastModified(allocation.getAudit().getLastModifiedDateUtc())
                .yearAndWeek(allocation.getYearAndWeek())
                .quantity(allocation.getQuantity())
                .bookedTeu(allocation.getBookedTeu())
                .build();
    }
}
