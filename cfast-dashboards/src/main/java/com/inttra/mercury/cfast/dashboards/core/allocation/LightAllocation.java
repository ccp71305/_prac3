package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
    private final int bookedTeu;
    private final int globalParticipantId;
    private final int yearAndWeek;
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private final LocalDateTime lastModified;

    @JsonIgnore
    @Override
    public String getKey() {
        return allocationId;
    }
}
