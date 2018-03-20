package com.inttra.mercury.cfast.dashboards.core.contract;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Value;

import java.time.LocalDateTime;

@Value
public class ContractAggregate implements HasKey<ContractAggrKey> {
    private final ContractAggrKey key;
    private final LocalDateTime effectiveFrom;
    private final LocalDateTime effectiveTo;
    private final long totalMqc;
    private final long totalSupplied;
    private final long totalAllocated;
    private final double totalBooked;
}

