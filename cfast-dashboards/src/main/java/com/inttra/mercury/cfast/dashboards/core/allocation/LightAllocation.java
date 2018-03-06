package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Builder
@Value
public class LightAllocation implements HasKey<String> {
    private final String allocationId;
    private final String supplyId;
    private final String forecastId;
    private final int quantity;
    private final double bookedTeu;
    private final int globalParticipantId;
    private final int yearAndWeek;
    private final LocalDateTime lastModified;

    @Override
    public String getKey() {
        return allocationId;
    }
}
