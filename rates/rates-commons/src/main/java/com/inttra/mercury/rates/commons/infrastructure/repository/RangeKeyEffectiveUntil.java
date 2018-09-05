package com.inttra.mercury.rates.commons.infrastructure.repository;

import lombok.Value;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Value
class RangeKeyEffectiveUntil {
    private final String rangeKey;

    public RangeKeyEffectiveUntil(LocalDate effectiveFrom) {
        this.rangeKey = DateTimeFormatter.ISO_DATE.format(effectiveFrom == null ? LocalDate.MIN : effectiveFrom);
    }
}
