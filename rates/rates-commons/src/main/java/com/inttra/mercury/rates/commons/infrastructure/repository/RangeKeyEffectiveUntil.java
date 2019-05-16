package com.inttra.mercury.rates.commons.infrastructure.repository;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
class RangeKeyEffectiveUntil {
    private String rangeKey;

    public RangeKeyEffectiveUntil(LocalDate effectiveFrom) {
        this.rangeKey = DateTimeFormatter.ISO_DATE.format(effectiveFrom == null ? LocalDate.MIN : effectiveFrom);
    }
}
