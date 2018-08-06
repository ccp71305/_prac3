package com.inttra.mercury.rates.infrastructure.repository;

import lombok.Value;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Value
public class RangeKeyStartFrom {
    private final String rangeKeyPrefix;

    RangeKeyStartFrom(LocalDate effectiveFrom) {
        this.rangeKeyPrefix = DateTimeFormatter.ISO_DATE.format(effectiveFrom == null ? LocalDate.MIN : effectiveFrom);
    }
}
