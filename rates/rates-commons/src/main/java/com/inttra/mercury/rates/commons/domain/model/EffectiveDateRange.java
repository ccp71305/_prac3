package com.inttra.mercury.rates.commons.domain.model;

import java.time.LocalDate;

public interface EffectiveDateRange {
    LocalDate getEffectiveFrom();

    LocalDate getEffectiveUntil();
}
