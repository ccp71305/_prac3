package com.inttra.mercury.cfast.dashboards.core.contract;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightContract implements HasKey<String>, Versioned {
    private String uniqueId;
    private int globalParticipantId;
    private Integer carrierParticipantId;
    private String contractNumber;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
    private int totalMqc;
    private double totalBooked;
    private Integer version;

    @JsonIgnore
    public boolean isActive(LocalDate date) {
        return !(date.isBefore(effectiveFrom) || date.isAfter(effectiveUntil));
    }

    @JsonIgnore
    public boolean isFuture(LocalDate date) {
        return date.isBefore(effectiveFrom);
    }

    @JsonIgnore
    @Override
    public String getKey() {
        return uniqueId;
    }
}
