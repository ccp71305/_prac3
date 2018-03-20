package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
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


    public boolean isActive(LocalDate date) {
        return !(date.isBefore(effectiveFrom) || date.isAfter(effectiveUntil));
    }

    public boolean isFuture(LocalDate date) {
        return date.isBefore(effectiveFrom);
    }

    @Override
    public String getKey() {
        return uniqueId;
    }
}
