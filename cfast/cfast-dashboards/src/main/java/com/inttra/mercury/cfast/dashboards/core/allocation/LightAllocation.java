package com.inttra.mercury.cfast.dashboards.core.allocation;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LightAllocation implements HasKey<String> {
    private String allocationId;
    private String supplyId;
    private String forecastId;
    private int quantity;
    private int bookedTeu;
    private int globalParticipantId;
    private int yearAndWeek;
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private LocalDateTime lastModified;

    @JsonIgnore
    @Override
    public String getKey() {
        return allocationId;
    }
}
